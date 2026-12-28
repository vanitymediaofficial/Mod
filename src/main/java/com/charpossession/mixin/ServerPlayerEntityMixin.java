package com.charpossession.mixin;

import com.charpossession.possession.PossessionManager;
import com.charpossession.possession.PossessionState;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keeps the original player body completely stationary (AFK) at its exact
 * pre-possession location while the player controls a possessed CharacterEntity.
 */
@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void charpossession$freezeOriginalBody(CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;
        PossessionManager.getState(self.getUuid()).ifPresent(state -> holdPosition(self, state));
    }

    private static void holdPosition(ServerPlayerEntity player, PossessionState state) {
        player.setVelocity(0.0, 0.0, 0.0);
        if (player.squaredDistanceTo(state.originalPlayerPos()) > 0.0001) {
            player.setPosition(state.originalPlayerPos());
        }
    }
}
