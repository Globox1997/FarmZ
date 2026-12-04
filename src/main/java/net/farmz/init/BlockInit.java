package net.farmz.init;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.farmz.FarmMain;
import net.farmz.block.*;
import net.farmz.block.entity.SprinklerBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public class BlockInit {

    public static final Block GLISTERING_SWEET_BERRY_BUSH = register("glistering_sweet_berry_bush", new GoldenCropBlock(Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GOLDEN_POTATOES = register("golden_potatoes", new GoldenCropBlock(null,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GOLDEN_CARROTS = register("golden_carrots", new GoldenCropBlock(null,
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GOLDEN_BEETROOTS = register("golden_beetroots", new GoldenCropBlock(Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GOLDEN_WHEAT = register("golden_wheat", new GoldenCropBlock(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GOLDEN_COCOA = register("golden_cocoa", new GoldenCocoaBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.2F, 3.0F).sound(SoundType.WOOD)
            .noOcclusion().pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GLISTERING_CAVE_VINES = register(
            "glistering_cave_vines",
            new GoldenCaveVinesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).randomTicks().noCollission().lightLevel(state -> 14).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GLISTERING_CAVE_VINES_PLANT = register(
            "glistering_cave_vines_plant",
            new GoldenCaveVinesBlock(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().lightLevel(state -> 14).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.DESTROY)), false, false);

    public static final Block GOLDEN_CHORUS_FLOWER = register(
            "golden_chorus_flower",
            new ChorusFlowerBlock(Blocks.CHORUS_PLANT, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).forceSolidOff().strength(0.4F).sound(SoundType.WOOD).noOcclusion().isValidSpawn(Blocks::never).pushReaction(PushReaction.DESTROY).isRedstoneConductor(Blocks::never)), false, false);

    public static final Block BEETHUUT_EGG = register("beethuut_egg", new BeethuutEggBlock(BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).forceSolidOn().strength(0.5F).sound(SoundType.METAL).randomTicks().noOcclusion().pushReaction(PushReaction.DESTROY)), true, true);

    public static final Block SPRINKLER = register("sprinkler", new SprinklerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).noOcclusion()), true, true);

    public static BlockEntityType<SprinklerBlockEntity> SPRINKLER_ENTITY;

    public static Block register(String id, Block block, boolean createItem, boolean itemGroup) {
        return register(FarmMain.identifierOf(id), block, createItem, itemGroup);
    }

    private static Block register(ResourceLocation id, Block block, boolean createItem, boolean itemGroup) {
        if (createItem) {
            Item item = Registry.register(BuiltInRegistries.ITEM, id, new BlockItem(block, new Item.Properties()));
            if (itemGroup) {
                ItemGroupEvents.modifyEntriesEvent(ItemInit.FARMZ_ITEM_GROUP).register(entries -> entries.accept(item));
            }
        }
        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    public static void init() {
        SPRINKLER_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "farmz:sprinkler_entity", BlockEntityType.Builder.of(SprinklerBlockEntity::new, SPRINKLER).build(null));
    }

}
