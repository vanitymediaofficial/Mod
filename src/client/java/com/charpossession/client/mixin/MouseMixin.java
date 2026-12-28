package com.charpossession.client.mixin;

import com.charpossession.client.camera.CharacterCameraController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Routes mouse look delta to the possessed CharacterEntity instead of rotating
 * the original AFK player body.
 */
@Mixin(Mouse.class)
public abstract class MouseMixin {
    @Shadow @Final private MinecraftClient client;
    @Shadow private double cursorDeltaX;
    @Shadow private double cursorDeltaY;

    @Inject(method = "updateMouse", at = @At("HEAD"), cancellable = true)
    private void charpossession$routeMouseToCharacter(double timeDelta, CallbackInfo ci) {
        if (!CharacterCameraController.isPossessing() || this.client.currentScreen != null) {
            return;
        }
        double sensitivity = this.client.options.getMouseSensitivity().getValue() * 0.6 + 0.2;
        double factor = sensitivity * sensitivity * sensitivity * 8.0;
        CharacterCameraController.addMouseDelta(this.cursorDeltaX * factor, this.cursorDeltaY * factor);
        this.cursorDeltaX = 0.0;
        this.cursorDeltaY = 0.0;
        ci.cancel();
    }
}
