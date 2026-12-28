package com.charpossession;

import com.charpossession.command.RemoveModelCommand;
import com.charpossession.command.SpawnModelCommand;
import com.charpossession.config.ModConfig;
import com.charpossession.inventory.CharacterInventoryScreenHandler;
import com.charpossession.network.ModNetworking;
import com.charpossession.possession.PossessionManager;
import com.charpossession.registry.ModEntities;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CharacterPossessionMod implements ModInitializer {
    public static final String MOD_ID = "charpossession";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ScreenHandlerType<CharacterInventoryScreenHandler> CHARACTER_INVENTORY_HANDLER =
            Registry.register(
                    Registries.SCREEN_HANDLER,
                    Identifier.of(MOD_ID, "character_inventory"),
                    new ScreenHandlerType<>(CharacterInventoryScreenHandler::new, FeatureFlags.VANILLA_FEATURES)
            );

    @Override
    public void onInitialize() {
        ModConfig.getInstance();
        ModEntities.register();
        ModNetworking.registerPackets();
        ModNetworking.registerServerReceivers();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            SpawnModelCommand.register(dispatcher);
            RemoveModelCommand.register(dispatcher);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                PossessionManager.onPlayerDisconnect(handler.player));

        ServerLifecycleEvents.SERVER_STOPPING.register(server ->
                PossessionManager.clearAll());

        // Keep original player bodies frozen/AFK at their pre-possession coordinates without any mixin
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (var player : server.getPlayerManager().getPlayerList()) {
                PossessionManager.getState(player.getUuid()).ifPresent(state -> {
                    player.setVelocity(0.0, 0.0, 0.0);
                    if (player.squaredDistanceTo(state.originalPlayerPos()) > 0.0001) {
                        player.setPosition(state.originalPlayerPos());
                    }
                });
            }
        });

        LOGGER.info("Character Possession & Animation Mod initialized.");
    }
}
