package com.charpossession.possession;

import net.minecraft.util.math.Vec3d;

import java.util.UUID;

/**
 * Tracks a single active possession session on the server.
 * Preserves the original player's exact position and rotation so the body remains AFK.
 */
public record PossessionState(
        UUID playerUuid,
        UUID characterUuid,
        Vec3d originalPlayerPos,
        float originalPlayerYaw,
        float originalPlayerPitch
) {}
