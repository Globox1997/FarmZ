package net.farmz.neoforge.client;

import me.shedaniel.autoconfig.AutoConfigClient;
import net.farmz.FarmMain;
import net.farmz.block.renderer.SprinklerBlockRenderer;
import net.farmz.config.FarmConfig;
import net.farmz.entity.model.BeethuutModel;
import net.farmz.entity.render.BeethuutRenderer;
import net.farmz.init.*;
import net.farmz.network.FarmClientPacket;
import net.farmz.network.packet.GoldItemChancePacket;
import net.farmz.particle.SprinklerParticle;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.List;

@Mod(value = FarmMain.MOD_ID, dist = Dist.CLIENT)
public class FarmNeoForgeClient {

    public FarmNeoForgeClient(IEventBus modBus, ModContainer container) {
        modBus.addListener(EntityRenderersEvent.RegisterLayerDefinitions.class, event -> {
            event.registerLayerDefinition(RenderInit.SPRINKLER_LAYER, SprinklerBlockRenderer::getTexturedModelData);
            event.registerLayerDefinition(RenderInit.BEETHUUT_LAYER, BeethuutModel::getTexturedModelData);
        });
        modBus.addListener(EntityRenderersEvent.RegisterRenderers.class, event -> {
            event.registerBlockEntityRenderer(BlockInit.SPRINKLER_ENTITY, SprinklerBlockRenderer::new);
            event.registerEntityRenderer(EntityInit.BEETHUUT, BeethuutRenderer::new);
        });
        modBus.addListener(RegisterParticleProvidersEvent.class, event -> event.registerSpriteSet(ParticleInit.SPRINKLER_PARTICLE, SprinklerParticle.DefaultFactory::new));
        modBus.addListener(RegisterColorHandlersEvent.BlockTintSources.class, event -> event.register(List.of(RenderInit.SPRINKLER_TINT), BlockInit.SPRINKLER));
        modBus.addListener(RegisterClientPayloadHandlersEvent.class,
                event -> event.register(GoldItemChancePacket.PACKET_ID, (payload, context) -> FarmClientPacket.handleGoldItemChances(payload)));

        NeoForge.EVENT_BUS.addListener(ItemTooltipEvent.class, event -> RenderInit.appendTooltip(event.getItemStack(), event.getToolTip()));

        container.registerExtensionPoint(IConfigScreenFactory.class, (modContainer, parent) -> AutoConfigClient.getConfigScreen(FarmConfig.class, parent).get());
        CompatInit.clientInit();
    }

}
