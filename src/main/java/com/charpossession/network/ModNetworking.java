package com.charpossession.network;

import com.charpossession.animation.AnimationRegistry;
import com.charpossession.possession.PossessionController;
import com.charpossession.possession.PossessionManager;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public final class ModNetworking {
    public static void registerPackets() {
        PayloadTypeRegistry.playS2C().register(PossessionPackets.PossessionStateS2CPayload.ID, PossessionPackets.PossessionStateS2CPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(PossessionPackets.ExitPossessionC2SPayload.ID, PossessionPackets.ExitPossessionC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(MovementPackets.ControlInputC2SPayload.ID, MovementPackets.ControlInputC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(MovementPackets.AttackC2SPayload.ID, MovementPackets.AttackC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AnimationPackets.TriggerAnimationC2SPayload.ID, AnimationPackets.TriggerAnimationC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(AnimationPackets.CancelAnimationC2SPayload.ID, AnimationPackets.CancelAnimationC2SPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(InventoryPackets.OpenCharacterInventoryC2SPayload.ID, InventoryPackets.OpenCharacterInventoryC2SPayload.CODEC);
    }

    public static void registerServerReceivers() {
        ServerPlayNetworking.registerGlobalReceiver(PossessionPackets.ExitPossessionC2SPayload.ID, (payload, context) ->
                context.server().execute(() -> PossessionManager.releasePossession(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(MovementPackets.ControlInputC2SPayload.ID, (payload, context) ->
                context.server().execute(() -> PossessionController.handleInput(context.player(), payload)));

        ServerPlayNetworking.registerGlobalReceiver(MovementPackets.AttackC2SPayload.ID, (payload, context) ->
                context.server().execute(() -> PossessionController.handleAttack(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(AnimationPackets.TriggerAnimationC2SPayload.ID, (payload, context) ->
                context.server().execute(() -> {
                    String animId = payload.animationId();
                    if (!AnimationRegistry.isValidCustom(animId)) return;
                    PossessionManager.getPossessedEntity(context.player()).ifPresent(character -> {
                        if (!character.isPlayingCustomAnimation()) {
                            character.playCustomAnimation(animId);
                        }
                    });
                }));

        ServerPlayNetworking.registerGlobalReceiver(AnimationPackets.CancelAnimationC2SPayload.ID, (payload, context) ->
                context.server().execute(() ->
                        PossessionManager.getPossessedEntity(context.player()).ifPresent(character ->
                                character.clearCustomAnimation())));

        ServerPlayNetworking.registerGlobalReceiver(InventoryPackets.OpenCharacterInventoryC2SPayload.ID, (payload, context) ->
                context.server().execute(() ->
                        PossessionManager.getPossessedEntity(context.player()).ifPresent(character ->
                                context.player().openHandledScreen(character.createInventoryScreenFactory()))));
    }

    private ModNetworking() {}
}
