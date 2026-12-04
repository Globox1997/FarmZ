package net.farmz.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.farmz.FarmMain;
import net.farmz.fabric.platform.FabricCropGrowthStorage;
import net.farmz.init.*;
import net.farmz.network.FarmServerPacket;
import net.farmz.network.packet.GoldItemChancePacket;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;

public class FarmFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        FarmMain.init();

        ParticleInit.register((id, particleType) -> Registry.register(BuiltInRegistries.PARTICLE_TYPE, id, particleType));
        SoundInit.register((id, soundEvent) -> Registry.register(BuiltInRegistries.SOUND_EVENT, id, soundEvent));
        BlockInit.register((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        EntityInit.register((id, entityType) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, entityType));
        ItemInit.register((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        BlockInit.registerBlockEntities((id, blockEntityType) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, blockEntityType));
        ItemInit.registerCreativeModeTab((id, creativeModeTab) -> Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id, creativeModeTab));

        EntityInit.registerAttributes(FabricDefaultAttributeRegistry::register);
        FabricCropGrowthStorage.init();

        LoaderInit.registerReloadListeners((id, listener) -> ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(id, listener));
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, serverResourceManager, success) -> LoaderInit.onDataPackReloaded(server, success));

        PayloadTypeRegistry.clientboundPlay().register(GoldItemChancePacket.PACKET_ID, GoldItemChancePacket.PACKET_CODEC);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> FarmServerPacket.syncGoldItemChances(handler.getPlayer()));
    }

}
