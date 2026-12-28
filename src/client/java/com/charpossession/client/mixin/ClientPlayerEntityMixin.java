package com.charpossession.client.mixin;

import com.charpossession.client.camera.CharacterCameraController;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses normal client-side movement packet sending for the original player body
 * while possessing a custom CharacterEntity.
 */
@Mixin(ClientPlayerEntity.class)
public abstract class ClientPlayerEntityMixin {
    @Inject(method = "sendMovementPackets", at = @At("HEAD"), cancellable = true)
    private void charpossession$suppressOriginalPlayerMovement(CallbackInfo ci) {
        if (CharacterCameraController.isPossessing()) {
            ci.cancel();
        }
    }
}
