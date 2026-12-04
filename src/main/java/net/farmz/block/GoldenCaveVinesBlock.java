package net.farmz.block;

import net.farmz.init.BlockInit;
import net.farmz.init.ItemInit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CaveVines;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class GoldenCaveVinesBlock extends Block {

    public static final IntegerProperty AGE = BlockStateProperties.AGE_25;

    public GoldenCaveVinesBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(AGE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level world, BlockPos pos, Player player, BlockHitResult hit) {
        Block.popResource(world, pos, new ItemStack(ItemInit.GLISTERING_GLOW_BERRIES, 1));

        float f = Mth.randomBetween(world.getRandom(), 0.8F, 1.2F);
        world.playSound(null, pos, SoundEvents.CAVE_VINES_PICK_BERRIES, SoundSource.BLOCKS, 1.0F, f);
        BlockState blockState = BuiltInRegistries.BLOCK.getValue(Identifier.withDefaultNamespace(BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().replace("glistering_", ""))).defaultBlockState().setValue(CaveVines.BERRIES, false).trySetValue(SprinklerBlock.GOLDEN, true);
        world.setBlock(pos, blockState, Block.UPDATE_CLIENTS);
        world.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, blockState));
        return InteractionResult.SUCCESS;
    }

    @Override
    protected ItemStack getCloneItemStack(LevelReader world, BlockPos pos, BlockState state, boolean includeData) {
        if (ItemInit.GOLDEN_CROP_ITEMS.containsKey(state.getBlock())) {
            return new ItemStack(ItemInit.GOLDEN_CROP_ITEMS.get(state.getBlock()));
        }
        return super.getCloneItemStack(world, pos, state, includeData);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        if (state.is(BlockInit.GLISTERING_CAVE_VINES) && state.getValue(AGE) < 25) {
            return true;
        }
        return false;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (random.nextDouble() < 0.11f) {
            BlockPos blockPos = pos.relative(Direction.DOWN);
            if (world.getBlockState(blockPos).isAir()) {
                int age = Math.min(state.getValue(AGE) + random.nextInt(2) + 1, 25);
                if (random.nextDouble() < 0.11f) {
                    world.setBlockAndUpdate(blockPos, state.setValue(AGE, age));
                } else {
                    world.setBlockAndUpdate(blockPos, Blocks.CAVE_VINES.defaultBlockState().setValue(AGE, age).setValue(SprinklerBlock.GOLDEN, true));
                }
                world.setBlockAndUpdate(pos, BlockInit.GLISTERING_CAVE_VINES_PLANT.defaultBlockState().setValue(AGE, state.getValue(AGE)));
            }
        }
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos blockPos = pos.relative(Direction.UP);
        BlockState blockState = world.getBlockState(blockPos);
        return blockState.is(Blocks.CAVE_VINES) || blockState.is(Blocks.CAVE_VINES_PLANT) || blockState.is(BlockInit.GLISTERING_CAVE_VINES)
                || blockState.is(BlockInit.GLISTERING_CAVE_VINES_PLANT) || blockState.isFaceSturdy(world, blockPos, Direction.DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader world, ScheduledTickAccess ticks, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.UP && !state.canSurvive(world, pos) && world instanceof LevelAccessor levelAccessor) {
            levelAccessor.destroyBlock(pos, true);
        }
        if (direction == Direction.DOWN && state.is(BlockInit.GLISTERING_CAVE_VINES_PLANT) && !neighborState.is(BlockTags.CAVE_VINES)) {
            return BlockInit.GLISTERING_CAVE_VINES.defaultBlockState().setValue(AGE, state.getValue(AGE));
        }

        return super.updateShape(state, world, ticks, pos, direction, neighborPos, neighborState, random);
    }

}
