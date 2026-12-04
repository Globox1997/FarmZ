package net.farmz.loader;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.farmz.init.BlockInit;
import net.farmz.init.ItemInit;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;

public class ModelLoader extends FabricModelProvider {

    public ModelLoader(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {
//        blockStateModelGenerator.registerCrop(BlockInit.GOLDEN_POTATOES, Properties.AGE_7, 0, 0, 1, 1, 2, 2, 2, 3);
//        blockStateModelGenerator.blockStateCollector.accept(VariantsBlockStateSupplier.create(BlockInit.GLISTERING_SWEET_BERRY_BUSH)
//                .coordinate(BlockStateVariantMap.create(Properties.AGE_3).register(stage -> BlockStateVariant.create()
//                        .put(VariantSettings.MODEL, blockStateModelGenerator.createSubModel(BlockInit.GLISTERING_SWEET_BERRY_BUSH, "_stage" + stage, Models.CROSS, TextureMap::cross)))));
    }

    @Override
    public void generateItemModels(ItemModelGenerators itemModelGenerator) {
        itemModelGenerator.generateFlatItem(ItemInit.GLISTERING_SWEET_BERRIES, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GLISTERING_GLOW_BERRIES, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_BEETROOT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_CHORUS_FRUIT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.POPPED_GOLDEN_CHORUS_FRUIT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.BAKED_GOLDEN_POTATO, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_POTATO, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_BREAD, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_COOKIE, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_COCOA_BEANS, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_WHEAT, ModelTemplates.FLAT_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_BEETROOT_SOUP, ModelTemplates.FLAT_ITEM);

        itemModelGenerator.generateFlatItem(ItemInit.COPPER_WATERING_CAN, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.GOLDEN_WATERING_CAN, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.IRON_WATERING_CAN, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.DIAMOND_WATERING_CAN, ModelTemplates.FLAT_HANDHELD_ITEM);
        itemModelGenerator.generateFlatItem(ItemInit.NETHERITE_WATERING_CAN, ModelTemplates.FLAT_HANDHELD_ITEM);
    }

}

