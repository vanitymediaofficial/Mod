package com.charpossession.network;

import com.charpossession.CharacterPossessionMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class MovementPackets {
    public record ControlInputC2SPayload(
            float forward,
            float strafe,
            boolean jump,
            boolean sprint,
            boolean crouch,
            float yaw,
            float pitch,
            int hotbarSlot
    ) implements CustomPayload {
        public static final Id<ControlInputC2SPayload> ID =
                new Id<>(Identifier.of(CharacterPossessionMod.MOD_ID, "control_input"));

        public static final PacketCodec<RegistryByteBuf, ControlInputC2SPayload> CODEC =
                PacketCodec.of(
                        (value, buf) -> {
                            buf.writeFloat(value.forward());
                            buf.writeFloat(value.strafe());
                            buf.writeBoolean(value.jump());
                            buf.writeBoolean(value.sprint());
                            buf.writeBoolean(value.crouch());
                            buf.writeFloat(value.yaw());
                            buf.writeFloat(value.pitch());
                            buf.writeVarInt(value.hotbarSlot());
                        },
                        buf -> new ControlInputC2SPayload(
                                buf.readFloat(),
                                buf.readFloat(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readBoolean(),
                                buf.readFloat(),
                                buf.readFloat(),
                                buf.readVarInt()
                        )
                );

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    public record AttackC2SPayload() implements CustomPayload {
        public static final Id<AttackC2SPayload> ID =
                new Id<>(Identifier.of(CharacterPossessionMod.MOD_ID, "character_attack"));
        public static final PacketCodec<RegistryByteBuf, AttackC2SPayload> CODEC =
                PacketCodec.unit(new AttackC2SPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private MovementPackets() {}
}
