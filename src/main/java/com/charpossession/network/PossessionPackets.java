package com.charpossession.network;

import com.charpossession.CharacterPossessionMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class PossessionPackets {
    public record PossessionStateS2CPayload(boolean possessing, int entityId) implements CustomPayload {
        public static final Id<PossessionStateS2CPayload> ID =
                new Id<>(Identifier.of(CharacterPossessionMod.MOD_ID, "possession_state"));
        public static final PacketCodec<RegistryByteBuf, PossessionStateS2CPayload> CODEC =
                PacketCodec.tuple(
                        PacketCodecs.BOOL, PossessionStateS2CPayload::possessing,
                        PacketCodecs.INTEGER, PossessionStateS2CPayload::entityId,
                        PossessionStateS2CPayload::new
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record ExitPossessionC2SPayload() implements CustomPayload {
        public static final Id<ExitPossessionC2SPayload> ID =
                new Id<>(Identifier.of(CharacterPossessionMod.MOD_ID, "exit_possession"));
        public static final PacketCodec<RegistryByteBuf, ExitPossessionC2SPayload> CODEC =
                PacketCodec.unit(new ExitPossessionC2SPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private PossessionPackets() {}
}
