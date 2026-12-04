package net.farmz.init;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockEntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.farmz.FarmMain;
import net.farmz.block.renderer.SprinklerBlockRenderer;
import net.farmz.data.FarmLoader;
import net.farmz.entity.model.BeethuutModel;
import net.farmz.entity.render.BeethuutRenderer;
import net.farmz.particle.SprinklerParticle;
import net.minecraft.ChatFormatting;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

@Environment(EnvType.CLIENT)
public class RenderInit {

    public static final ModelLayerLocation SPRINKLER_LAYER = new ModelLayerLocation(FarmMain.identifierOf("sprinkler_render_layer"), "sprinkler_render_layer");

    public static final ModelLayerLocation BEETHUUT_LAYER = new ModelLayerLocation(FarmMain.identifierOf("beethuut_render_layer"), "beethuut_render_layer");

    public static void init() {
        ModelLayerRegistry.registerModelLayer(SPRINKLER_LAYER, SprinklerBlockRenderer::getTexturedModelData);
        // Blocks
        BlockEntityRendererRegistry.register(BlockInit.SPRINKLER_ENTITY, SprinklerBlockRenderer::new);

        // Particle
        ParticleProviderRegistry.getInstance().register(ParticleInit.SPRINKLER_PARTICLE, SprinklerParticle.DefaultFactory::new);

        BlockColorRegistry.register(List.of(new BlockTintSource() {
            @Override
            public int color(BlockState state) {
                return 3708358;
            }

            @Override
            public int colorInWorld(BlockState state, BlockAndTintGetter world, BlockPos pos) {
                return world != null && world.getBlockEntity(pos) != null ? BiomeColors.getAverageWaterColor(world, pos) : 3708358;
            }

            @Override
            public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter world, BlockPos pos) {
                return this.colorInWorld(state, world, pos);
            }
        }), BlockInit.SPRINKLER);

        EntityRendererRegistry.register(EntityInit.BEETHUUT, BeethuutRenderer::new);
        ModelLayerRegistry.registerModelLayer(BEETHUUT_LAYER, BeethuutModel::getTexturedModelData);

        ItemTooltipCallback.EVENT.register((stack, tooltipContext, tooltipType, lines) -> {
            Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.containsKey(itemId)) {
                lines.add(Component.translatable("item.farmz.golden_crop_chance", FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.get(itemId)).withStyle(ChatFormatting.DARK_GREEN));
            }
        });

        CompatInit.clientInit();
    }

}
