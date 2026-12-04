package net.farmz.loader;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.farmz.init.BlockInit;
import net.farmz.init.ItemInit;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import java.util.concurrent.CompletableFuture;

public class BlockTagLoader extends FabricTagsProvider.BlockTagsProvider {

    public BlockTagLoader(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
            builder(BlockTags.FLOWERS).add(BlockInit.GOLDEN_CHORUS_FLOWER.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GOLDEN_CHORUS_FLOWER.builtInRegistryHolder().key());
            builder(BlockTags.SWORD_EFFICIENT).add(BlockInit.GOLDEN_CHORUS_FLOWER.builtInRegistryHolder().key());

            builder(BlockTags.CROPS).add(BlockInit.GLISTERING_SWEET_BERRY_BUSH.builtInRegistryHolder().key());
            builder(BlockTags.FALL_DAMAGE_RESETTING).add(BlockInit.GLISTERING_SWEET_BERRY_BUSH.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GLISTERING_SWEET_BERRY_BUSH.builtInRegistryHolder().key());
            builder(BlockTags.SWORD_EFFICIENT).add(BlockInit.GLISTERING_SWEET_BERRY_BUSH.builtInRegistryHolder().key());

            builder(BlockTags.CROPS).add(BlockInit.GOLDEN_POTATOES.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GOLDEN_POTATOES.builtInRegistryHolder().key());
            builder(BlockTags.MAINTAINS_FARMLAND).add(BlockInit.GOLDEN_POTATOES.builtInRegistryHolder().key());

            builder(BlockTags.CROPS).add(BlockInit.GOLDEN_WHEAT.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GOLDEN_WHEAT.builtInRegistryHolder().key());
            builder(BlockTags.MAINTAINS_FARMLAND).add(BlockInit.GOLDEN_WHEAT.builtInRegistryHolder().key());

            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GOLDEN_COCOA.builtInRegistryHolder().key());
            builder(BlockTags.SWORD_EFFICIENT).add(BlockInit.GOLDEN_COCOA.builtInRegistryHolder().key());

            builder(BlockTags.CROPS).add(BlockInit.GOLDEN_CARROTS.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GOLDEN_CARROTS.builtInRegistryHolder().key());
            builder(BlockTags.MAINTAINS_FARMLAND).add(BlockInit.GOLDEN_CARROTS.builtInRegistryHolder().key());

            builder(BlockTags.CROPS).add(BlockInit.GOLDEN_BEETROOTS.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GOLDEN_BEETROOTS.builtInRegistryHolder().key());
            builder(BlockTags.MAINTAINS_FARMLAND).add(BlockInit.GOLDEN_BEETROOTS.builtInRegistryHolder().key());

            builder(BlockTags.BEE_GROWABLES).add(BlockInit.GLISTERING_CAVE_VINES.builtInRegistryHolder().key());
            builder(BlockTags.BEE_GROWABLES).add(BlockInit.GLISTERING_CAVE_VINES_PLANT.builtInRegistryHolder().key());
            builder(BlockTags.CLIMBABLE).add(BlockInit.GLISTERING_CAVE_VINES.builtInRegistryHolder().key());
            builder(BlockTags.CLIMBABLE).add(BlockInit.GLISTERING_CAVE_VINES_PLANT.builtInRegistryHolder().key());
            builder(BlockTags.CAVE_VINES).add(BlockInit.GLISTERING_CAVE_VINES.builtInRegistryHolder().key());
            builder(BlockTags.CAVE_VINES).add(BlockInit.GLISTERING_CAVE_VINES_PLANT.builtInRegistryHolder().key());
            builder(BlockTags.MOSS_REPLACEABLE).add(BlockInit.GLISTERING_CAVE_VINES.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GLISTERING_CAVE_VINES.builtInRegistryHolder().key());
            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.GLISTERING_CAVE_VINES_PLANT.builtInRegistryHolder().key());
            builder(BlockTags.SWORD_EFFICIENT).add(BlockInit.GLISTERING_CAVE_VINES.builtInRegistryHolder().key());
            builder(BlockTags.SWORD_EFFICIENT).add(BlockInit.GLISTERING_CAVE_VINES_PLANT.builtInRegistryHolder().key());

            builder(BlockTags.MINEABLE_WITH_AXE).add(BlockInit.SPRINKLER.builtInRegistryHolder().key());
    }
}
