package com.charpossession.network;

import com.charpossession.CharacterPossessionMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class AnimationPackets {
    public record TriggerAnimationC2SPayload(String animationId) implements CustomPayload {
        public static final Id<TriggerAnimationC2SPayload> ID =
                new Id<>(Identifier.of(CharacterPossessionMod.MOD_ID, "trigger_animation"));
        public static final PacketCodec<RegistryByteBuf, TriggerAnimationC2SPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.STRING, TriggerAnimationC2SPayload::animationId,
                        TriggerAnimationC2SPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record CancelAnimationC2SPayload() implements CustomPayload {
        public static final Id<CancelAnimationC2SPayload> ID =
                new Id<>(Identifier.of(CharacterPossessionMod.MOD_ID, "cancel_animation"));
        public static final PacketCodec<RegistryByteBuf, CancelAnimationC2SPayload> CODEC =
                PacketCodec.unit(new CancelAnimationC2SPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private AnimationPackets() {}
}
