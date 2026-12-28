package com.charpossession.entity;

import com.charpossession.animation.AnimationRegistry;
import com.charpossession.animation.CharacterAnimationManager;
import com.charpossession.inventory.CharacterInventory;
import com.charpossession.inventory.CharacterInventoryScreenHandler;
import com.charpossession.possession.PossessionManager;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Base entity for all three custom Blockbench characters (Happy, Sad, Black Face).
 * Features:
 * - Complete server-side damage immunity & infinite survival (removable only via /removemodel).
 * - Independent 41-slot inventory persisted to NBT.
 * - Full GeckoLib animation controller integration.
 * - Direct server-authoritative movement driven by PossessionController inputs.
 */
public abstract class CharacterEntity extends PathAwareEntity implements GeoEntity {
    private static final TrackedData<Optional<UUID>> POSSESSOR_UUID =
            DataTracker.registerData(CharacterEntity.class, TrackedDataHandlerRegistry.OPTIONAL_UUID);
    private static final TrackedData<String> ACTIVE_CUSTOM_ANIM =
            DataTracker.registerData(CharacterEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<Boolean> CROUCHING =
            DataTracker.registerData(CharacterEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Integer> LANDING_TICKS =
            DataTracker.registerData(CharacterEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Integer> STANDING_TICKS =
            DataTracker.registerData(CharacterEntity.class, TrackedDataHandlerRegistry.INTEGER);

    private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
    private final CharacterInventory characterInventory = new CharacterInventory();
    private int customAnimRemainingTicks = 0;
    private boolean wasOnGround = true;

    protected CharacterEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
        this.setPersistent();
        this.setInvulnerable(true);
    }

    public abstract CharacterVariant getVariant();

    public static DefaultAttributeContainer.Builder createCharacterAttributes() {
        return PathAwareEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.28)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 2.0)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 0.6);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(POSSESSOR_UUID, Optional.empty());
        builder.add(ACTIVE_CUSTOM_ANIM, "");
        builder.add(CROUCHING, false);
        builder.add(LANDING_TICKS, 0);
        builder.add(STANDING_TICKS, 0);
    }

    @Override
    protected void initGoals() {
        // No autonomous AI; controlled exclusively by possession inputs.
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        CharacterAnimationManager.registerControllers(this, controllers);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.geoCache;
    }

    // --- Infinite Health & Complete Damage Immunity ---

    @Override
    public boolean isInvulnerable() {
        return true;
    }

    @Override
    public boolean isInvulnerableTo(DamageSource damageSource) {
        return true;
    }

    @Override
    public boolean damage(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean isFireImmune() {
        return true;
    }

    @Override
    public boolean canBreatheInWater() {
        return true;
    }

    @Override
    protected void tickInVoid() {
        // Prevent void death; keep character safe.
    }

    @Override
    public void kill() {
        // Only removable via /removemodel (forceRemoveByCommand).
    }

    public void forceRemoveByCommand() {
        if (!this.getWorld().isClient()) {
            getPossessorUuid().ifPresent(uuid -> {
                if (this.getServer() != null) {
                    ServerPlayerEntity player = this.getServer().getPlayerManager().getPlayer(uuid);
                    if (player != null) {
                        PossessionManager.releasePossession(player);
                    }
                }
            });
        }
        this.discard();
    }

    // --- Interaction (Shift + Right Click to possess) ---

    @Override
    protected ActionResult interactMob(PlayerEntity player, Hand hand) {
        if (hand == Hand.MAIN_HAND && player.isSneaking()) {
            if (!this.getWorld().isClient() && player instanceof ServerPlayerEntity serverPlayer) {
                PossessionManager.tryEnterPossession(serverPlayer, this);
            }
            return ActionResult.SUCCESS;
        }
        return super.interactMob(player, hand);
    }

    // --- Tick & Animation Timers ---

    @Override
    public void tick() {
        super.tick();
        if (!this.getWorld().isClient()) {
            // Landing detection for transition animation
            boolean onGround = this.isOnGround();
            if (!wasOnGround && onGround && this.fallDistance > 0.5f) {
                this.dataTracker.set(LANDING_TICKS, 12);
                this.fallDistance = 0.0f;
            }
            wasOnGround = onGround;

            int landTicks = getLandingTicks();
            if (landTicks > 0) {
                this.dataTracker.set(LANDING_TICKS, landTicks - 1);
            }

            int standTicks = getStandingTransitionTicks();
            if (standTicks > 0) {
                this.dataTracker.set(STANDING_TICKS, standTicks - 1);
            }

            // Custom cinematic animation countdown
            if (customAnimRemainingTicks > 0) {
                customAnimRemainingTicks--;
                if (customAnimRemainingTicks == 0) {
                    clearCustomAnimation();
                }
            }

            // Item pickup when possessed
            if (isPossessed()) {
                pickupNearbyItems();
            }
        }
    }

    private void pickupNearbyItems() {
        Box box = this.getBoundingBox().expand(1.0, 0.5, 1.0);
        List<ItemEntity> items = this.getWorld().getEntitiesByClass(ItemEntity.class, box, e -> !e.cannotPickup());
        for (ItemEntity itemEntity : items) {
            if (this.characterInventory.insertStack(itemEntity.getStack())) {
                if (itemEntity.getStack().isEmpty()) {
                    itemEntity.discard();
                }
            }
        }
    }

    /**
     * Applies validated control inputs from the possessing player.
     * Movement and jump are completely locked while playing a custom cinematic animation.
     */
    public void applyPossessionInput(float forward, float strafe, boolean jump, boolean sprint, boolean crouch, float yaw, float pitch) {
        this.setYaw(yaw);
        this.setHeadYaw(yaw);
        this.setBodyYaw(yaw);
        this.setPitch(pitch);

        if (isPlayingCustomAnimation()) {
            // Lock WASD and Jump while cinematic animation plays
            this.setVelocity(0.0, this.getVelocity().y, 0.0);
            this.setSprinting(false);
            return;
        }

        boolean wasCrouching = isCrouching();
        setCrouching(crouch);
        if (wasCrouching && !crouch) {
            this.dataTracker.set(STANDING_TICKS, 12);
        }

        this.setSprinting(sprint && forward > 0.1f && !crouch);

        float speed = crouch ? 0.11f : (sprint ? 0.28f : 0.21f);
        Vec3d input = new Vec3d(strafe, 0.0, forward);
        if (input.lengthSquared() > 1.0) {
            input = input.normalize();
        }

        double rad = Math.toRadians(yaw);
        double sin = Math.sin(rad);
        double cos = Math.cos(rad);
        double vx = (input.x * cos - input.z * sin) * speed;
        double vz = (input.z * cos + input.x * sin) * speed;

        double vy = this.getVelocity().y;
        if (jump && this.isOnGround()) {
            vy = 0.42;
        } else if (jump && this.isTouchingWater()) {
            vy = 0.12;
        }

        this.setVelocity(vx, vy, vz);
        this.velocityModified = true;
    }

    // --- State Getters/Setters ---

    public Optional<UUID> getPossessorUuid() {
        return this.dataTracker.get(POSSESSOR_UUID);
    }

    public void setPossessorUuid(UUID uuid) {
        this.dataTracker.set(POSSESSOR_UUID, Optional.ofNullable(uuid));
    }

    public boolean isPossessed() {
        return getPossessorUuid().isPresent();
    }

    public String getActiveCustomAnimation() {
        return this.dataTracker.get(ACTIVE_CUSTOM_ANIM);
    }

    public boolean isPlayingCustomAnimation() {
        String anim = getActiveCustomAnimation();
        return anim != null && !anim.isEmpty();
    }

    public void playCustomAnimation(String animId) {
        AnimationRegistry.CustomAnimationEntry entry = AnimationRegistry.getCustom(animId);
        if (entry == null) return;
        this.dataTracker.set(ACTIVE_CUSTOM_ANIM, animId);
        this.customAnimRemainingTicks = entry.durationTicks();
        this.setVelocity(0.0, this.getVelocity().y, 0.0);
        this.setSprinting(false);
    }

    public void clearCustomAnimation() {
        this.dataTracker.set(ACTIVE_CUSTOM_ANIM, "");
        this.customAnimRemainingTicks = 0;
    }

    public boolean isCrouching() {
        return this.dataTracker.get(CROUCHING);
    }

    public void setCrouching(boolean crouching) {
        this.dataTracker.set(CROUCHING, crouching);
        this.setSneaking(crouching);
    }

    public int getLandingTicks() {
        return this.dataTracker.get(LANDING_TICKS);
    }

    public int getStandingTransitionTicks() {
        return this.dataTracker.get(STANDING_TICKS);
    }

    public CharacterInventory getCharacterInventory() {
        return this.characterInventory;
    }

    public NamedScreenHandlerFactory createInventoryScreenFactory() {
        return new SimpleNamedScreenHandlerFactory(
                (syncId, playerInv, player) -> new CharacterInventoryScreenHandler(syncId, playerInv, this.characterInventory),
                Text.literal(getVariant().getDisplayName() + " Inventory")
        );
    }

    @Override
    public boolean canImmediatelyDespawn(double distanceSquared) {
        return false;
    }

    // --- NBT Persistence ---

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        this.characterInventory.writeNbt(nbt, this.getRegistryManager());
        getPossessorUuid().ifPresent(uuid -> nbt.putUuid("PossessorUuid", uuid));
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.characterInventory.readNbt(nbt, this.getRegistryManager());
        // On server restart/world reload, clear active possession so no player is stuck.
        setPossessorUuid(null);
        clearCustomAnimation();
    }
}
