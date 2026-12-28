package com.charpossession.command;

import com.charpossession.entity.CharacterEntity;
import com.charpossession.entity.CharacterVariant;
import com.charpossession.registry.ModEntities;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public final class SpawnModelCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("spawnmodel")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("happy").executes(ctx -> spawn(ctx.getSource(), CharacterVariant.HAPPY)))
                .then(CommandManager.literal("sad").executes(ctx -> spawn(ctx.getSource(), CharacterVariant.SAD)))
                .then(CommandManager.literal("blackface").executes(ctx -> spawn(ctx.getSource(), CharacterVariant.BLACK_FACE)))
        );
    }

    private static int spawn(ServerCommandSource source, CharacterVariant variant) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("This command must be run by a player."));
            return 0;
        }

        ServerWorld world = source.getWorld();
        Vec3d look = player.getRotationVector();
        Vec3d target = player.getPos().add(look.x * 2.5, 0.0, look.z * 2.5);
        BlockPos safePos = findSafeSpawnPos(world, BlockPos.ofFloored(target));

        CharacterEntity entity = ModEntities.getByVariant(variant).create(world);
        if (entity == null) {
            source.sendError(Text.literal("Failed to create character entity."));
            return 0;
        }

        float facingYaw = player.getYaw() + 180.0f;
        entity.refreshPositionAndAngles(safePos.getX() + 0.5, safePos.getY(), safePos.getZ() + 0.5, facingYaw, 0.0f);
        entity.setHeadYaw(facingYaw);
        entity.setBodyYaw(facingYaw);
        world.spawnEntity(entity);

        source.sendFeedback(() -> Text.literal("§aSpawned " + variant.getDisplayName() + " character."), true);
        return 1;
    }

    private static BlockPos findSafeSpawnPos(ServerWorld world, BlockPos origin) {
        BlockPos pos = origin;
        for (int i = 0; i < 6; i++) {
            if (world.isAir(pos) && world.isAir(pos.up())) {
                return pos;
            }
            pos = pos.up();
        }
        return origin;
    }

    private SpawnModelCommand() {}
}
