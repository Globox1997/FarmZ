package net.farmz.block;

import net.farmz.entity.BeethuutEntity;
import net.farmz.init.EntityInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BeethuutEggBlock extends Block {

    private static final VoxelShape SHAPE = Block.box(3.0, -1.0, 3.0, 13.0, 11.0, 13.0);

    public static final IntegerProperty HATCH = BlockStateProperties.HATCH;

    public BeethuutEggBlock(Properties settings) {
        super(settings);
        this.registerDefaultState(this.stateDefinition.any().setValue(HATCH, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HATCH);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    protected boolean canPlantOnTop(BlockState floor, BlockGetter world, BlockPos pos) {
        return floor.is(BlockTags.DIRT) || floor.is(Blocks.FARMLAND);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
        BlockPos blockPos = pos.below();
        return this.canPlantOnTop(world.getBlockState(blockPos), world, blockPos);
    }

    public int getHatchStage(BlockState state) {
        return state.getValue(HATCH);
    }

    private boolean isReadyToHatch(BlockState state) {
        return this.getHatchStage(state) == 2;
    }

    @Override
    protected void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        if (world.getRawBrightness(pos, 0) >= 9 && random.nextFloat() < 0.8f) {
            if (!this.isReadyToHatch(state)) {
                world.playSound(null, pos, SoundEvents.SNIFFER_EGG_CRACK, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
                world.setBlock(pos, state.setValue(HATCH, this.getHatchStage(state) + 1), Block.UPDATE_CLIENTS);
            } else {
                world.playSound(null, pos, SoundEvents.SNIFFER_EGG_HATCH, SoundSource.BLOCKS, 0.7F, 0.9F + random.nextFloat() * 0.2F);
                if (!world.isClientSide()) {
                    world.destroyBlock(pos, false);
                    BeethuutEntity beethuutEntity = EntityInit.BEETHUUT.create(world, EntitySpawnReason.BREEDING);
                    if (beethuutEntity != null) {
                        Vec3 vec3d = Vec3.atCenterOf(pos);
                        beethuutEntity.snapTo(vec3d.x(), vec3d.y(), vec3d.z(), Mth.wrapDegrees(world.getRandom().nextFloat() * 360.0F), 0.0F);
                        world.addFreshEntity(beethuutEntity);
                    }
                }
            }
        }
    }

}
