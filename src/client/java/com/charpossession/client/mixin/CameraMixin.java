package com.charpossession.client.mixin;

import com.charpossession.client.camera.CharacterCameraController;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.BlockView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Applies smooth mouse-controlled yaw/pitch to the Camera for all three F5 modes
 * (First Person, Third Person Back, Third Person Front) when possessing a character.
 */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow
    protected abstract void setRotation(float yaw, float pitch);

    @Inject(method = "update", at = @At("HEAD"))
    private void charpossession$syncCameraOrientation(BlockView area, Entity focusedEntity, boolean thirdPerson, boolean inverseView, float tickDelta, CallbackInfo ci) {
        if (!CharacterCameraController.isPossessing() || focusedEntity == null) return;
        focusedEntity.setYaw(CharacterCameraController.getYaw());
        focusedEntity.setPitch(CharacterCameraController.getPitch());
    }
}
