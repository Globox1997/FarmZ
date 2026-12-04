package net.farmz.init;

import net.farmz.FarmMain;
import net.farmz.data.FarmLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

public class RenderInit {

    public static final ModelLayerLocation SPRINKLER_LAYER = new ModelLayerLocation(FarmMain.identifierOf("sprinkler_render_layer"), "sprinkler_render_layer");

    public static final ModelLayerLocation BEETHUUT_LAYER = new ModelLayerLocation(FarmMain.identifierOf("beethuut_render_layer"), "beethuut_render_layer");

    public static final BlockTintSource SPRINKLER_TINT = new BlockTintSource() {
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
    };

    public static void appendTooltip(ItemStack stack, List<Component> lines) {
        Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.containsKey(itemId)) {
            lines.add(Component.translatable("item.farmz.golden_crop_chance", FarmLoader.CLIENT_GOLD_CHANCE_ITEMS.get(itemId)).withStyle(ChatFormatting.DARK_GREEN));
        }
    }

}
