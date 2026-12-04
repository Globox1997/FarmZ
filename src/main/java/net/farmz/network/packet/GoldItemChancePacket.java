package net.farmz.network.packet;

import net.farmz.FarmMain;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import java.util.HashMap;
import java.util.Map;

public record GoldItemChancePacket(Map<Identifier, Integer> goldChanceItems) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GoldItemChancePacket> PACKET_ID = new CustomPacketPayload.Type<>(FarmMain.identifierOf("gold_item_chance_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GoldItemChancePacket> PACKET_CODEC = ByteBufCodecs.<RegistryFriendlyByteBuf, Identifier, Integer, Map<Identifier, Integer>>map(HashMap::new, Identifier.STREAM_CODEC, ByteBufCodecs.VAR_INT)
            .map(GoldItemChancePacket::new, GoldItemChancePacket::goldChanceItems);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

}
