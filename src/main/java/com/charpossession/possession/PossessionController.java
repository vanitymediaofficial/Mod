package com.charpossession.possession;

import com.charpossession.entity.CharacterEntity;
import com.charpossession.network.MovementPackets;
import net.minecraft.entity.Entity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;

import java.util.List;

/**
 * Server-side controller applying validated client movement & interaction inputs
 * directly to the possessed CharacterEntity while leaving the original player untouched.
 */
public final class PossessionController {
    public static void handleInput(ServerPlayerEntity player, MovementPackets.ControlInputC2SPayload payload) {
        PossessionManager.getPossessedEntity(player).ifPresent(character -> {
            character.applyPossessionInput(
                    clamp(payload.forward()),
                    clamp(payload.strafe()),
                    payload.jump(),
                    payload.sprint(),
                    payload.crouch(),
                    payload.yaw(),
                    clampPitch(payload.pitch())
            );
            character.getCharacterInventory().setSelectedSlot(payload.hotbarSlot());
        });
    }

    public static void handleAttack(ServerPlayerEntity player) {
        PossessionManager.getPossessedEntity(player).ifPresent(character -> {
            if (character.isPlayingCustomAnimation()) return;
            Box reach = character.getBoundingBox().expand(2.5, 1.0, 2.5);
            List<Entity> targets = character.getWorld().getOtherEntities(character, reach,
                    e -> e != player && e.isAttackable());
            if (!targets.isEmpty()) {
                character.tryAttack(targets.getFirst());
            }
        });
    }

    private static float clamp(float v) {
        return Math.max(-1.0f, Math.min(1.0f, v));
    }

    private static float clampPitch(float pitch) {
        return Math.max(-90.0f, Math.min(90.0f, pitch));
    }

    private PossessionController() {}
}
