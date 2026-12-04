package net.farmz.init;

import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.farmz.FarmMain;
import net.farmz.block.GoldenCropBlock;
import net.farmz.compat.GoldenTomatoCropBodyBlock;
import net.farmz.compat.GoldenTomatoCropHeadBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class CompatInit {

    // Farm and Charm
    public static Item GLISTERING_STRAWBERRY;
    public static Item GOLDEN_BARLEY;
    public static Item GOLDEN_CORN;
    public static Item GOLDEN_LETTUCE;
    public static Item GOLDEN_OAT;
    public static Item GOLDEN_ONION;
    public static Item GOLDEN_TOMATO;

    public static Block GLISTERING_STRAWBERRY_CROP;
    public static Block GOLDEN_CORN_CROP;
    public static Block GOLDEN_BARLEY_CROP;
    public static Block GOLDEN_LETTUCE_CROP;
    public static Block GOLDEN_OAT_CROP;
    public static Block GOLDEN_ONION_CROP;
    public static Block GOLDEN_TOMATO_CROP;
    public static Block GOLDEN_TOMATO_CROP_BODY;

    public static void init() {
        if (FabricLoader.getInstance().isModLoaded("farm_and_charm") && FabricLoader.getInstance().isModLoaded("brewery")) {
            ResourceManagerHelper.registerBuiltinResourcePack(FarmMain.identifierOf("brewery_charm_farmz_compat"), FabricLoader.getInstance().getModContainer("farmz").orElseThrow(),
                    ResourcePackActivationType.DEFAULT_ENABLED);
        }
        if (FabricLoader.getInstance().isModLoaded("farm_and_charm")) {
            ResourceManagerHelper.registerBuiltinResourcePack(FarmMain.identifierOf("farm_and_charm_farmz_compat"), FabricLoader.getInstance().getModContainer("farmz").orElseThrow(),
                    ResourcePackActivationType.DEFAULT_ENABLED);

            GLISTERING_STRAWBERRY = ItemInit.register("glistering_strawberry", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(2).saturationModifier(1.2F).build())));
            GOLDEN_CORN = ItemInit.register("golden_corn", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.2F).build())));
            GOLDEN_LETTUCE = ItemInit.register("golden_lettuce", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(6).saturationModifier(1.2F).build())));
            GOLDEN_ONION = ItemInit.register("golden_onion", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.2F).build())));
            GOLDEN_TOMATO = ItemInit.register("golden_tomato", new Item(new Item.Properties().food(new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).build())));

            GOLDEN_BARLEY = ItemInit.register("golden_barley", new Item(new Item.Properties()));
            GOLDEN_OAT = ItemInit.register("golden_oat", new Item(new Item.Properties()));

            GLISTERING_STRAWBERRY_CROP = BlockInit.register("glistering_strawberry_crop", new GoldenCropBlock(null,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);
            GOLDEN_CORN_CROP = BlockInit.register("golden_corn_crop", new GoldenCropBlock(null,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);
            GOLDEN_BARLEY_CROP = BlockInit.register("golden_barley_crop", new GoldenCropBlock(null,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);
            GOLDEN_LETTUCE_CROP = BlockInit.register("golden_lettuce_crop", new GoldenCropBlock(null,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);
            GOLDEN_OAT_CROP = BlockInit.register("golden_oat_crop", new GoldenCropBlock(null,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);
            GOLDEN_ONION_CROP = BlockInit.register("golden_onion_crop", new GoldenCropBlock(null,
                    BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);

            GOLDEN_TOMATO_CROP = BlockInit.register("golden_tomato_crop", GoldenTomatoCropHeadBlock.create(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)), false, false);
            GOLDEN_TOMATO_CROP_BODY = BlockInit.register("golden_tomato_crop_body", GoldenTomatoCropBodyBlock.create(BlockBehaviour.Properties.ofFullCopy(Blocks.SWEET_BERRY_BUSH)), false, false);

            ItemInit.GOLDEN_CROP_ITEMS.put(GLISTERING_STRAWBERRY_CROP, GLISTERING_STRAWBERRY);
            ItemInit.GOLDEN_CROP_ITEMS.put(GOLDEN_CORN_CROP, GOLDEN_CORN);
            ItemInit.GOLDEN_CROP_ITEMS.put(GOLDEN_BARLEY_CROP, GOLDEN_BARLEY);
            ItemInit.GOLDEN_CROP_ITEMS.put(GOLDEN_LETTUCE_CROP, GOLDEN_LETTUCE);
            ItemInit.GOLDEN_CROP_ITEMS.put(GOLDEN_OAT_CROP, GOLDEN_OAT);
            ItemInit.GOLDEN_CROP_ITEMS.put(GOLDEN_ONION_CROP, GOLDEN_ONION);
            ItemInit.GOLDEN_CROP_ITEMS.put(GOLDEN_TOMATO_CROP, GOLDEN_TOMATO);
            ItemInit.GOLDEN_CROP_ITEMS.put(GOLDEN_TOMATO_CROP_BODY, GOLDEN_TOMATO);
        }
    }

    public static void clientInit() {
        if (FabricLoader.getInstance().isModLoaded("farm_and_charm")) {
            BlockRenderLayerMap.INSTANCE.putBlock(GLISTERING_STRAWBERRY_CROP, RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(GOLDEN_CORN_CROP, RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(GOLDEN_BARLEY_CROP, RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(GOLDEN_LETTUCE_CROP, RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(GOLDEN_OAT_CROP, RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(GOLDEN_ONION_CROP, RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(GOLDEN_TOMATO_CROP, RenderType.cutout());
            BlockRenderLayerMap.INSTANCE.putBlock(GOLDEN_TOMATO_CROP_BODY, RenderType.cutout());
        }
    }
}
