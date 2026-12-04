package net.farmz.init;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.farmz.FarmMain;
import net.farmz.block.*;
import net.farmz.block.entity.SprinklerBlockEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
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
import java.util.function.Function;

public class BlockInit {

    public static final Block GLISTERING_SWEET_BERRY_BUSH = register("glistering_sweet_berry_bush", settings -> new GoldenCropBlock(Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0), settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED), false, false);

    public static final Block GOLDEN_POTATOES = register("golden_potatoes", settings -> new GoldenCropBlock(null, settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED), false, false);

    public static final Block GOLDEN_CARROTS = register("golden_carrots", settings -> new GoldenCropBlock(null, settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED), false, false);

    public static final Block GOLDEN_BEETROOTS = register("golden_beetroots", settings -> new GoldenCropBlock(Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED), false, false);

    public static final Block GOLDEN_WHEAT = register("golden_wheat", settings -> new GoldenCropBlock(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0), settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED), false, false);

    public static final Block GOLDEN_COCOA = register("golden_cocoa", GoldenCocoaBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.2F, 3.0F).sound(SoundType.WOOD)
            .noOcclusion().pushReaction(PushReaction.POPPED), false, false);

    public static final Block GLISTERING_CAVE_VINES = register(
            "glistering_cave_vines",
            GoldenCaveVinesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).randomTicks().noCollision().lightLevel(state -> 14).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.POPPED), false, false);

    public static final Block GLISTERING_CAVE_VINES_PLANT = register(
            "glistering_cave_vines_plant",
            GoldenCaveVinesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().lightLevel(state -> 14).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.POPPED), false, false);

    public static final Block GOLDEN_CHORUS_FLOWER = register(
            "golden_chorus_flower",
            settings -> new ChorusFlowerBlock(Blocks.CHORUS_PLANT, settings), BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).forceSolidOff().strength(0.4F).sound(SoundType.WOOD).noOcclusion().isValidSpawn(Blocks::never).pushReaction(PushReaction.POPPED).isRedstoneConductor(Blocks::never), false, false);

    public static final Block BEETHUUT_EGG = register("beethuut_egg", BeethuutEggBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).forceSolidOn().strength(0.5F).sound(SoundType.METAL).randomTicks().noOcclusion().pushReaction(PushReaction.POPPED), true, true);

    public static final Block SPRINKLER = register("sprinkler", SprinklerBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).noOcclusion(), true, true);

    public static BlockEntityType<SprinklerBlockEntity> SPRINKLER_ENTITY;

    public static Block register(String id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings, boolean createItem, boolean itemGroup) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, FarmMain.identifierOf(id));
        Block block = Registry.register(BuiltInRegistries.BLOCK, key, factory.apply(settings.setId(key)));
        if (createItem) {
            ResourceKey<Item> itemKey = ResourceKey.create(Registries.ITEM, key.identifier());
            BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(itemKey));
            blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
            Item item = Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
            if (itemGroup) {
                CreativeModeTabEvents.modifyOutputEvent(ItemInit.FARMZ_ITEM_GROUP).register(entries -> entries.accept(item));
            }
        }
        return block;
    }

    public static void init() {
        SPRINKLER_ENTITY = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, "farmz:sprinkler_entity", FabricBlockEntityTypeBuilder.create(SprinklerBlockEntity::new, SPRINKLER).build());
    }

}
