package net.farmz.loader;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.farmz.init.ItemInit;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import java.util.concurrent.CompletableFuture;

public class ItemTagLoader extends FabricTagsProvider.ItemTagsProvider {

    public ItemTagLoader(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture) {
        super(output, registriesFuture);
    }

    @Override
    protected void addTags(HolderLookup.Provider wrapperLookup) {
        builder(ItemTags.HEAD_ARMOR).add(ItemInit.FARMERS_HAT.builtInRegistryHolder().key());

        builder(ItemTags.FOX_FOOD).add(ItemInit.GLISTERING_SWEET_BERRIES.builtInRegistryHolder().key());
        builder(ItemTags.FOX_FOOD).add(ItemInit.GLISTERING_GLOW_BERRIES.builtInRegistryHolder().key());

        builder(ItemTags.PIG_FOOD).add(ItemInit.GOLDEN_POTATO.builtInRegistryHolder().key());
        builder(ItemTags.PIG_FOOD).add(ItemInit.GOLDEN_BEETROOT.builtInRegistryHolder().key());
        builder(ItemTags.PIG_FOOD).add(Items.GOLDEN_CARROT.builtInRegistryHolder().key());
    }
}
