package net.farmz.network;

import net.farmz.data.FarmLoader;
import net.farmz.network.packet.GoldItemChancePacket;
import net.farmz.platform.Services;
import net.minecraft.server.level.ServerPlayer;
import java.util.HashMap;

public class FarmServerPacket {

    public static void syncGoldItemChances(ServerPlayer serverPlayerEntity) {
        Services.network().sendToPlayer(serverPlayerEntity, new GoldItemChancePacket(new HashMap<>(FarmLoader.GOLD_CHANCE_ITEMS)));
    }
}
