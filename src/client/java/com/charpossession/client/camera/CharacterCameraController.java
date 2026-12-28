package com.charpossession.client.camera;

import com.charpossession.entity.CharacterEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.Perspective;
import net.minecraft.entity.Entity;

/**
 * Tracks client-side possession camera state and restores the original player's
 * perspective (First Person / Third Person Back / Third Person Front) when possession ends.
 */
public final class CharacterCameraController {
    private static boolean possessing = false;
    private static int possessedEntityId = -1;
    private static Perspective savedPerspective = Perspective.FIRST_PERSON;
    private static float yaw = 0.0f;
    private static float pitch = 0.0f;

    public static boolean isPossessing() {
        return possessing;
    }

    public static int getPossessedEntityId() {
        return possessedEntityId;
    }

    public static CharacterEntity getPossessedEntity(MinecraftClient client) {
        if (!possessing || client.world == null) return null;
        Entity e = client.world.getEntityById(possessedEntityId);
        return (e instanceof CharacterEntity c) ? c : null;
    }

    public static void enterPossession(MinecraftClient client, int entityId) {
        savedPerspective = client.options.getPerspective();
        possessing = true;
        possessedEntityId = entityId;
        CharacterEntity character = getPossessedEntity(client);
        if (character != null) {
            yaw = character.getYaw();
            pitch = character.getPitch();
            client.setCameraEntity(character);
        }
    }

    public static void exitPossession(MinecraftClient client) {
        possessing = false;
        possessedEntityId = -1;
        if (client.player != null) {
            client.setCameraEntity(client.player);
        }
        client.options.setPerspective(savedPerspective);
    }

    public static void addMouseDelta(double deltaX, double deltaY) {
        yaw += (float) deltaX * 0.15f;
        pitch = Math.max(-90.0f, Math.min(90.0f, pitch + (float) deltaY * 0.15f));
    }

    public static float getYaw() {
        return yaw;
    }

    public static float getPitch() {
        return pitch;
    }

    private CharacterCameraController() {}
}
