package net.farmz.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.particle.v1.ParticleFactoryRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.farmz.FarmMain;
import net.farmz.block.renderer.SprinklerBlockRenderer;
import net.farmz.data.FarmLoader;
import net.farmz.entity.model.BeethuutModel;
import net.farmz.entity.render.BeethuutRenderer;
import net.farmz.particle.SprinklerParticle;
import net.minecraft.ChatFormatting;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class RenderInit {

    public static final ModelLayerLocation SPRINKLER_LAYER = new ModelLayerLocation(FarmMain.identifierOf("sprinkler_render_layer"), "sprinkler_render_layer");

    public static final ModelLayerLocation BEETHUUT_LAYER = new ModelLayerLocation(FarmMain.identifierOf("beethuut_render_layer"), "beethuut_render_layer");

    public static void init() {
        EntityModelLayerRegistry.registerModelLayer(SPRINKLER_LAYER, SprinklerBlockRenderer::getTexturedModelData);
        // Blocks
        BlockEntityRenderers.register(BlockInit.SPRINKLER_ENTITY, SprinklerBlockRenderer::new);

        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GLISTERING_SWEET_BERRY_BUSH, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GOLDEN_POTATOES, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GOLDEN_BEETROOTS, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GOLDEN_CARROTS, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GLISTERING_CAVE_VINES, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GLISTERING_CAVE_VINES_PLANT, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GOLDEN_CHORUS_FLOWER, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GOLDEN_WHEAT, RenderType.cutout());
        BlockRenderLayerMap.INSTANCE.putBlock(BlockInit.GOLDEN_COCOA, RenderType.cutout());

        // Particle
        ParticleFactoryRegistry.getInstance().register(ParticleInit.SPRINKLER_PARTICLE, SprinklerParticle.DefaultFactory::new);

        ColorProviderRegistry.BLOCK.register((state, world, pos, tintIndex) -> world != null && world.getBlockEntity(pos) != null ? BiomeColors.getAverageWaterColor(world, pos) : 3708358, BlockInit.SPRINKLER);

        EntityRendererRegistry.register(EntityInit.BEETHUUT, BeethuutRenderer::new);
        EntityModelLayerRegistry.registerModelLayer(BEETHUUT_LAYER, BeethuutModel::getTexturedModelData);

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.containsKey(itemId)) {
                lines.add(Component.translatable("item.farmz.golden_crop_chance", FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.get(itemId)).withStyle(ChatFormatting.DARK_GREEN));
            }
        });

        CompatInit.clientInit();
    }

}
