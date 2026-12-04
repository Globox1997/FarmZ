package net.farmz.init;

import net.farmz.FarmMain;
import net.farmz.block.*;
import net.farmz.block.entity.SprinklerBlockEntity;
import net.farmz.mixin.misc.ChorusFlowerBlockInvoker;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class BlockInit {

    public static Block GLISTERING_SWEET_BERRY_BUSH;
    public static Block GOLDEN_POTATOES;
    public static Block GOLDEN_CARROTS;
    public static Block GOLDEN_BEETROOTS;
    public static Block GOLDEN_WHEAT;
    public static Block GOLDEN_COCOA;
    public static Block GLISTERING_CAVE_VINES;
    public static Block GLISTERING_CAVE_VINES_PLANT;
    public static Block GOLDEN_CHORUS_FLOWER;
    public static Block BEETHUUT_EGG;
    public static Block SPRINKLER;

    public static BlockEntityType<SprinklerBlockEntity> SPRINKLER_ENTITY;

    public static void register(BiConsumer<Identifier, Block> registrar) {
        GLISTERING_SWEET_BERRY_BUSH = create(registrar, "glistering_sweet_berry_bush", settings -> new GoldenCropBlock(Block.box(1.0, 0.0, 1.0, 15.0, 16.0, 15.0), settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED));
        GOLDEN_POTATOES = create(registrar, "golden_potatoes", settings -> new GoldenCropBlock(null, settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED));
        GOLDEN_CARROTS = create(registrar, "golden_carrots", settings -> new GoldenCropBlock(null, settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED));
        GOLDEN_BEETROOTS = create(registrar, "golden_beetroots", settings -> new GoldenCropBlock(Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED));
        GOLDEN_WHEAT = create(registrar, "golden_wheat", settings -> new GoldenCropBlock(Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0), settings),
            BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().instabreak().sound(SoundType.CROP).pushReaction(PushReaction.POPPED));
        GOLDEN_COCOA = create(registrar, "golden_cocoa", GoldenCocoaBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).strength(0.2F, 3.0F).sound(SoundType.WOOD)
            .noOcclusion().pushReaction(PushReaction.POPPED));
        GLISTERING_CAVE_VINES = create(registrar, 
            "glistering_cave_vines",
            GoldenCaveVinesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).randomTicks().noCollision().lightLevel(state -> 14).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.POPPED));
        GLISTERING_CAVE_VINES_PLANT = create(registrar, 
            "glistering_cave_vines_plant",
            GoldenCaveVinesBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollision().lightLevel(state -> 14).instabreak().sound(SoundType.CAVE_VINES).pushReaction(PushReaction.POPPED));
        GOLDEN_CHORUS_FLOWER = create(registrar, 
            "golden_chorus_flower",
            settings -> ChorusFlowerBlockInvoker.farmz$create(Blocks.CHORUS_PLANT, settings), BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).forceSolidOff().strength(0.4F).sound(SoundType.WOOD).noOcclusion().isValidSpawn((state, level, pos, entityType) -> false).pushReaction(PushReaction.POPPED).isRedstoneConductor((state, level, pos) -> false));
        BEETHUUT_EGG = create(registrar, "beethuut_egg", BeethuutEggBlock::new, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_GREEN).forceSolidOn().strength(0.5F).sound(SoundType.METAL).randomTicks().noOcclusion().pushReaction(PushReaction.POPPED));
        SPRINKLER = create(registrar, "sprinkler", SprinklerBlock::new, BlockBehaviour.Properties.ofFullCopy(Blocks.BARREL).noOcclusion());
    }

    private static Block create(BiConsumer<Identifier, Block> registrar, String id, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties settings) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, FarmMain.identifierOf(id));
        Block block = factory.apply(settings.setId(key));
        registrar.accept(key.identifier(), block);
        return block;
    }

    public static void registerBlockEntities(BiConsumer<Identifier, BlockEntityType<?>> registrar) {
        SPRINKLER_ENTITY = new BlockEntityType<>(SprinklerBlockEntity::new, Set.of(SPRINKLER));
        registrar.accept(FarmMain.identifierOf("sprinkler_entity"), SPRINKLER_ENTITY);
    }

}
