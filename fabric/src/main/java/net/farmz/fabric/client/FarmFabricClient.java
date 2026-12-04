package net.farmz.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.farmz.block.renderer.SprinklerBlockRenderer;
import net.farmz.entity.model.BeethuutModel;
import net.farmz.entity.render.BeethuutRenderer;
import net.farmz.init.*;
import net.farmz.network.FarmClientPacket;
import net.farmz.network.packet.GoldItemChancePacket;
import net.farmz.particle.SprinklerParticle;

import java.util.List;

public class FarmFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ModelLayerRegistry.registerModelLayer(RenderInit.SPRINKLER_LAYER, SprinklerBlockRenderer::getTexturedModelData);
        BlockEntityRendererRegistry.register(BlockInit.SPRINKLER_ENTITY, SprinklerBlockRenderer::new);
        ParticleProviderRegistry.getInstance().register(ParticleInit.SPRINKLER_PARTICLE, SprinklerParticle.DefaultFactory::new);
        BlockColorRegistry.register(List.of(RenderInit.SPRINKLER_TINT), BlockInit.SPRINKLER);
        EntityRendererRegistry.register(EntityInit.BEETHUUT, BeethuutRenderer::new);
        ModelLayerRegistry.registerModelLayer(RenderInit.BEETHUUT_LAYER, BeethuutModel::getTexturedModelData);
        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> RenderInit.appendTooltip(stack, lines));
        CompatInit.clientInit();

        ClientPlayNetworking.registerGlobalReceiver(GoldItemChancePacket.PACKET_ID, (payload, context) -> context.client().execute(() -> FarmClientPacket.handleGoldItemChances(payload)));
    }

}
