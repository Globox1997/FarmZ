package net.farmz.network.packet;

import net.farmz.FarmMain;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.Map;

public record GoldItemChancePacket(Map<ResourceLocation, Integer> goldChanceItems) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<GoldItemChancePacket> PACKET_ID = new CustomPacketPayload.Type<>(FarmMain.identifierOf("gold_item_chance_packet"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GoldItemChancePacket> PACKET_CODEC = StreamCodec.ofMember((value, buf) -> {
        buf.writeMap(value.goldChanceItems, FriendlyByteBuf::writeResourceLocation, FriendlyByteBuf::writeInt);
    }, buf -> new GoldItemChancePacket(buf.readMap(FriendlyByteBuf::readResourceLocation, FriendlyByteBuf::readInt)));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PACKET_ID;
    }

}
