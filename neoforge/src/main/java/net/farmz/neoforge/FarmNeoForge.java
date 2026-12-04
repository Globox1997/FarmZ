package net.farmz.neoforge;

import net.farmz.FarmMain;
import net.farmz.init.*;
import net.farmz.neoforge.platform.NeoForgeCropGrowthStorage;
import net.farmz.network.FarmServerPacket;
import net.farmz.network.packet.GoldItemChancePacket;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(FarmMain.MOD_ID)
public class FarmNeoForge {

    public FarmNeoForge(IEventBus modBus) {
        FarmMain.init();

        modBus.addListener(RegisterEvent.class, FarmNeoForge::register);
        modBus.addListener(EntityAttributeCreationEvent.class, event -> EntityInit.registerAttributes(event::put));
        modBus.addListener(RegisterPayloadHandlersEvent.class,
                event -> event.registrar("1").optional().playToClient(GoldItemChancePacket.PACKET_ID, GoldItemChancePacket.PACKET_CODEC));

        NeoForge.EVENT_BUS.addListener(AddServerReloadListenersEvent.class, event -> LoaderInit.registerReloadListeners(event::addListener));
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer player) {
                FarmServerPacket.syncGoldItemChances(player);
            }
        });
        NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, event -> {
            if (event.getPlayer() == null) {
                LoaderInit.onDataPackReloaded(event.getPlayerList().getServer(), true);
            }
        });
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.PARTICLE_TYPE, helper -> ParticleInit.register(helper::register));
        event.register(Registries.SOUND_EVENT, helper -> SoundInit.register(helper::register));
        event.register(Registries.BLOCK, helper -> BlockInit.register(helper::register));
        event.register(Registries.ENTITY_TYPE, helper -> EntityInit.register(helper::register));
        event.register(Registries.ITEM, helper -> ItemInit.register(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> BlockInit.registerBlockEntities(helper::register));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> ItemInit.registerCreativeModeTab(helper::register));
        event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, helper -> helper.register(FarmMain.identifierOf("crop_growth_times"), NeoForgeCropGrowthStorage.CROP_GROWTH_TIMES));
    }

}
