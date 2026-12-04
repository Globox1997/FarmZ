package net.farmz.init;

import net.farmz.data.BiomeGrowthLoader;
import net.farmz.data.CropGrowthLoader;
import net.farmz.data.FarmLoader;
import net.farmz.network.FarmServerPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.PreparableReloadListener;

import java.util.function.BiConsumer;

public class LoaderInit {

    public static void registerReloadListeners(BiConsumer<Identifier, PreparableReloadListener> registrar) {
        registrar.accept(FarmLoader.ID, new FarmLoader());
        registrar.accept(CropGrowthLoader.ID, new CropGrowthLoader());
        registrar.accept(BiomeGrowthLoader.ID, new BiomeGrowthLoader());
    }

    public static void onDataPackReloaded(MinecraftServer server, boolean success) {
        BiomeGrowthLoader.clearCache();
        if (success) {
            for (int i = 0; i < server.getPlayerList().getPlayers().size(); i++) {
                ServerPlayer serverPlayerEntity = server.getPlayerList().getPlayers().get(i);

                FarmServerPacket.syncGoldItemChances(serverPlayerEntity);
            }
            FarmLoader.LOGGER.info("Finished reload on {}", Thread.currentThread());
        } else {
            FarmLoader.LOGGER.error("Failed to reload on {}", Thread.currentThread());
        }
    }
}
