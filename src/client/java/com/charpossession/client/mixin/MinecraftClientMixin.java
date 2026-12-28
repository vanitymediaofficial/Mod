package com.charpossession.client.mixin;

import com.charpossession.client.camera.CharacterCameraController;
import com.charpossession.entity.CharacterEntity;
import com.charpossession.network.AnimationPackets;
import com.charpossession.network.InventoryPackets;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Intercepts:
 * 1. ESC while a custom cinematic animation is active -> cancels the animation instead of pausing.
 * 2. Inventory key (E) while possessing -> opens the character's independent inventory instead of player's.
 * Note: F5 perspective cycling is natively supported because cameraEntity is set to the possessed CharacterEntity.
 */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void charpossession$interceptScreens(Screen screen, CallbackInfo ci) {
        MinecraftClient self = (MinecraftClient) (Object) this;
        if (!CharacterCameraController.isPossessing() || screen == null) return;

        String screenName = screen.getClass().getSimpleName();

        // ESC while a custom cinematic animation is active -> cancel animation instead of opening pause menu
        if (screenName.equals("GameMenuScreen")) {
            CharacterEntity character = CharacterCameraController.getPossessedEntity(self);
            if (character != null && character.isPlayingCustomAnimation()) {
                ClientPlayNetworking.send(new AnimationPackets.CancelAnimationC2SPayload());
                ci.cancel();
            }
            return;
        }

        // Inventory key (E) while possessing -> open character's independent inventory instead of player's
        if (screenName.equals("InventoryScreen")) {
            ClientPlayNetworking.send(new InventoryPackets.OpenCharacterInventoryC2SPayload());
            ci.cancel();
        }
    }
}
