package com.charpossession.client.hud;

import com.charpossession.client.camera.CharacterCameraController;
import com.charpossession.entity.CharacterEntity;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

/**
 * Displays "Press ESC to cancel animation" at the top-left corner while a
 * custom cinematic animation is playing on the possessed character.
 */
public final class AnimationHudOverlay {
    private static final Text CANCEL_PROMPT = Text.literal("Press ESC to cancel animation");

    public static void register() {
        HudRenderCallback.EVENT.register(AnimationHudOverlay::render);
    }

    private static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (!CharacterCameraController.isPossessing()) return;

        CharacterEntity character = CharacterCameraController.getPossessedEntity(client);
        if (character == null || !character.isPlayingCustomAnimation()) return;

        int x = 10;
        int y = 10;
        int width = client.textRenderer.getWidth(CANCEL_PROMPT);
        context.fill(x - 4, y - 3, x + width + 4, y + 11, 0xAA000000);
        context.drawTextWithShadow(client.textRenderer, CANCEL_PROMPT, x, y, 0xFFFFFF);
    }

    private AnimationHudOverlay() {}
}
