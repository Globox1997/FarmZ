package net.farmz.network;

import net.farmz.data.FarmLoader;
import net.farmz.network.packet.GoldItemChancePacket;

public class FarmClientPacket {

    public static void handleGoldItemChances(GoldItemChancePacket payload) {
        FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.clear();
        FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.putAll(payload.goldChanceItems());
    }
}
