package com.charpossession.network;

import com.charpossession.CharacterPossessionMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public final class InventoryPackets {
    public record OpenCharacterInventoryC2SPayload() implements CustomPayload {
        public static final Id<OpenCharacterInventoryC2SPayload> ID =
                new Id<>(Identifier.of(CharacterPossessionMod.MOD_ID, "open_character_inventory"));
        public static final PacketCodec<RegistryByteBuf, OpenCharacterInventoryC2SPayload> CODEC =
                PacketCodec.unit(new OpenCharacterInventoryC2SPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return ID;
        }
    }

    private InventoryPackets() {}
}
