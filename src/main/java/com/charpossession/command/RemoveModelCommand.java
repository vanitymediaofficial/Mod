package com.charpossession.command;

import com.charpossession.entity.CharacterEntity;
import com.charpossession.entity.CharacterVariant;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;

import java.util.List;

public final class RemoveModelCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("removemodel")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("all").executes(ctx -> remove(ctx.getSource(), null)))
                .then(CommandManager.literal("happy").executes(ctx -> remove(ctx.getSource(), CharacterVariant.HAPPY)))
                .then(CommandManager.literal("sad").executes(ctx -> remove(ctx.getSource(), CharacterVariant.SAD)))
                .then(CommandManager.literal("blackface").executes(ctx -> remove(ctx.getSource(), CharacterVariant.BLACK_FACE)))
        );
    }

    private static int remove(ServerCommandSource source, CharacterVariant filter) {
        ServerWorld world = source.getWorld();
        Box searchBox = Box.of(source.getPosition(), 128, 128, 128);
        List<CharacterEntity> entities = world.getEntitiesByClass(
                CharacterEntity.class,
                searchBox,
                e -> filter == null || e.getVariant() == filter
        );

        for (CharacterEntity entity : entities) {
            entity.forceRemoveByCommand();
        }

        int count = entities.size();
        source.sendFeedback(() -> Text.literal("§eRemoved " + count + " spawned character(s)."), true);
        return count;
    }

    private RemoveModelCommand() {}
}
