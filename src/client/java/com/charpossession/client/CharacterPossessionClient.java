package com.charpossession.client;

import com.charpossession.CharacterPossessionMod;
import com.charpossession.animation.AnimationRegistry;
import com.charpossession.client.camera.CharacterCameraController;
import com.charpossession.client.gui.CharacterGui;
import com.charpossession.client.gui.CharacterInventoryScreen;
import com.charpossession.client.hud.AnimationHudOverlay;
import com.charpossession.client.input.CharacterKeybinds;
import com.charpossession.client.renderer.CharacterRenderer;
import com.charpossession.entity.CharacterEntity;
import com.charpossession.network.AnimationPackets;
import com.charpossession.network.InventoryPackets;
import com.charpossession.network.MovementPackets;
import com.charpossession.network.PossessionPackets;
import com.charpossession.registry.ModEntities;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;

public class CharacterPossessionClient implements ClientModInitializer {
    private static int selectedHotbarSlot = 0;

    @Override
    public void onInitializeClient() {
        EntityRendererRegistry.register(ModEntities.HAPPY_CHARACTER, CharacterRenderer::new);
        EntityRendererRegistry.register(ModEntities.SAD_CHARACTER, CharacterRenderer::new);
        EntityRendererRegistry.register(ModEntities.BLACK_FACE_CHARACTER, CharacterRenderer::new);

        HandledScreens.register(CharacterPossessionMod.CHARACTER_INVENTORY_HANDLER, CharacterInventoryScreen::new);
        CharacterKeybinds.register();
        AnimationHudOverlay.register();

        // Receive S2C possession state updates
        ClientPlayNetworking.registerGlobalReceiver(PossessionPackets.PossessionStateS2CPayload.ID, (payload, context) ->
                context.client().execute(() -> {
                    if (payload.possessing()) {
                        CharacterCameraController.enterPossession(context.client(), payload.entityId());
                    } else {
                        CharacterCameraController.exitPossession(context.client());
                        CharacterKeybinds.clearStates();
                    }
                }));

        ClientTickEvents.END_CLIENT_TICK.register(CharacterPossessionClient::onClientTick);
    }

    private static void onClientTick(MinecraftClient client) {
        // Open Z Config GUI
        while (CharacterKeybinds.OPEN_GUI_KEY.wasPressed()) {
            client.setScreen(new CharacterGui());
        }

        if (!CharacterCameraController.isPossessing()) {
            return;
        }

        CharacterEntity character = CharacterCameraController.getPossessedEntity(client);
        if (character == null) {
            CharacterCameraController.exitPossession(client);
            return;
        }

        // Exit possession on SHIFT + RIGHT CLICK
        if (client.currentScreen == null && client.options.sneakKey.isPressed() && client.options.useKey.wasPressed()) {
            ClientPlayNetworking.send(new PossessionPackets.ExitPossessionC2SPayload());
            return;
        }

        // Trigger custom animations ONLY while possessing
        if (client.currentScreen == null) {
            for (AnimationRegistry.CustomAnimationEntry entry : AnimationRegistry.getCustomAnimations()) {
                if (CharacterKeybinds.wasAnimationKeyJustPressed(client, entry.id())) {
                    ClientPlayNetworking.send(new AnimationPackets.TriggerAnimationC2SPayload(entry.id()));
                    break;
                }
            }
        }

        // Left-click attack
        if (client.currentScreen == null && client.options.attackKey.wasPressed()) {
            ClientPlayNetworking.send(new MovementPackets.AttackC2SPayload());
        }

        // Send movement input to server (server locks movement if a custom animation is playing)
        boolean playingAnim = character.isPlayingCustomAnimation();
        float forward = 0.0f;
        float strafe = 0.0f;
        boolean jump = false;
        boolean sprint = false;
        boolean crouch = false;

        if (!playingAnim && client.currentScreen == null) {
            if (client.options.forwardKey.isPressed()) forward += 1.0f;
            if (client.options.backKey.isPressed()) forward -= 1.0f;
            if (client.options.leftKey.isPressed()) strafe += 1.0f;
            if (client.options.rightKey.isPressed()) strafe -= 1.0f;
            jump = client.options.jumpKey.isPressed();
            sprint = client.options.sprintKey.isPressed();
            crouch = client.options.sneakKey.isPressed();
        }

        float yaw = CharacterCameraController.getYaw();
        float pitch = CharacterCameraController.getPitch();
        if (client.player != null) {
            selectedHotbarSlot = client.player.getInventory().selectedSlot;
            yaw = client.player.getYaw();
            pitch = client.player.getPitch();
            character.setYaw(yaw);
            character.setHeadYaw(yaw);
            character.setBodyYaw(yaw);
            character.setPitch(pitch);
        }

        ClientPlayNetworking.send(new MovementPackets.ControlInputC2SPayload(
                forward,
                strafe,
                jump,
                sprint,
                crouch,
                yaw,
                pitch,
                selectedHotbarSlot
        ));
    }
}
