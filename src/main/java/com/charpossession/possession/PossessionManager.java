package com.charpossession.possession;

import com.charpossession.entity.CharacterEntity;
import com.charpossession.network.PossessionPackets;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative manager for active character possessions.
 * Ensures:
 * - No two players can possess the same character simultaneously.
 * - Original player body remains at its exact original location (no riding/teleport/deletion).
 * - Safe cleanup on disconnect, death, removal, or server shutdown.
 */
public final class PossessionManager {
    private static final Map<UUID, PossessionState> BY_PLAYER = new ConcurrentHashMap<>();
    private static final Map<UUID, UUID> BY_CHARACTER = new ConcurrentHashMap<>();

    public static boolean isPossessing(ServerPlayerEntity player) {
        return player != null && BY_PLAYER.containsKey(player.getUuid());
    }

    public static Optional<PossessionState> getState(UUID playerUuid) {
        return Optional.ofNullable(BY_PLAYER.get(playerUuid));
    }

    public static Optional<CharacterEntity> getPossessedEntity(ServerPlayerEntity player) {
        PossessionState state = BY_PLAYER.get(player.getUuid());
        if (state == null) return Optional.empty();
        ServerWorld world = player.getServerWorld();
        if (world.getEntity(state.characterUuid()) instanceof CharacterEntity character) {
            return Optional.of(character);
        }
        return Optional.empty();
    }

    public static boolean tryEnterPossession(ServerPlayerEntity player, CharacterEntity character) {
        if (player == null || character == null) return false;
        if (isPossessing(player)) {
            player.sendMessage(Text.literal("§eYou are already possessing a character."), true);
            return false;
        }
        if (BY_CHARACTER.containsKey(character.getUuid())) {
            player.sendMessage(Text.literal("§cThis character is already possessed by another player."), true);
            return false;
        }

        PossessionState state = new PossessionState(
                player.getUuid(),
                character.getUuid(),
                player.getPos(),
                player.getYaw(),
                player.getPitch()
        );
        BY_PLAYER.put(player.getUuid(), state);
        BY_CHARACTER.put(character.getUuid(), player.getUuid());
        character.setPossessorUuid(player.getUuid());

        ServerPlayNetworking.send(player, new PossessionPackets.PossessionStateS2CPayload(true, character.getId()));
        player.sendMessage(Text.literal("§aPossessing " + character.getVariant().getDisplayName() + ". Press SHIFT + RIGHT CLICK to return."), true);
        return true;
    }

    public static void releasePossession(ServerPlayerEntity player) {
        if (player == null) return;
        PossessionState state = BY_PLAYER.remove(player.getUuid());
        if (state == null) return;

        BY_CHARACTER.remove(state.characterUuid());
        if (player.getServerWorld().getEntity(state.characterUuid()) instanceof CharacterEntity character) {
            character.setPossessorUuid(null);
            character.clearCustomAnimation();
            character.setVelocity(0.0, character.getVelocity().y, 0.0);
        }

        // Ensure original player body is exactly at its original coordinates & orientation
        player.setPosition(state.originalPlayerPos());
        player.setYaw(state.originalPlayerYaw());
        player.setPitch(state.originalPlayerPitch());
        player.setVelocity(0.0, 0.0, 0.0);
        player.velocityModified = true;

        ServerPlayNetworking.send(player, new PossessionPackets.PossessionStateS2CPayload(false, -1));
        player.sendMessage(Text.literal("§7Returned to your original body."), true);
    }

    public static void onPlayerDisconnect(ServerPlayerEntity player) {
        releasePossession(player);
    }

    public static void clearAll() {
        BY_PLAYER.clear();
        BY_CHARACTER.clear();
    }

    private PossessionManager() {}
}
