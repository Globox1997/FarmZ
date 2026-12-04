package net.farmz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.FarmMain;
import net.farmz.block.SprinklerBlock;
import net.farmz.init.BlockInit;
import net.farmz.util.CropGrowthUtil;
import net.farmz.util.GoldenCropUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.VegetationBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CropBlock.class)
public abstract class CropBlockMixin extends VegetationBlock {

    public CropBlockMixin(Properties settings) {
        super(settings);
    }

    @WrapOperation(method = "growCrops", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CropBlock;getStateForAge(I)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState applyGrowthMixin(CropBlock instance, int age, Operation<BlockState> original, Level world, BlockPos pos, BlockState state) {
        return getGrowthState(world, pos, state, age, original.call(instance, age));
    }

    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CropBlock;getStateForAge(I)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState randomTickMixin(CropBlock instance, int age, Operation<BlockState> original, BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        return getGrowthState(world, pos, state, age, original.call(instance, age));
    }

    @Unique
    private BlockState getGrowthState(Level world, BlockPos pos, BlockState state, int age, BlockState grownState) {
        if (age == getMaxAge()) {
            if (state.is(Blocks.BEETROOTS) && world.getBlockState(pos.below()).hasProperty(SprinklerBlock.EGG) && world.getBlockState(pos.below()).getValue(SprinklerBlock.EGG)) {
                world.setBlockAndUpdate(pos.below(), world.getBlockState(pos.below()).setValue(SprinklerBlock.EGG, false));
                return BlockInit.BEETHUUT_EGG.defaultBlockState();
            } else if (state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
                Block block = BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("golden_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath()));
                if (!block.defaultBlockState().isAir()) {
                    return BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("golden_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath())).defaultBlockState();
                }
                block = BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("glistering_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath()));
                if (!block.defaultBlockState().isAir()) {
                    return BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("glistering_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath())).defaultBlockState();
                }
            }
        }
        if (state.hasProperty(SprinklerBlock.GOLDEN)) {
            return grownState.trySetValue(SprinklerBlock.GOLDEN, state.getValue(SprinklerBlock.GOLDEN));
        }
        return grownState;
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CropBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void initMixin(CropBlock instance, BlockState blockState, Operation<Void> original) {
        original.call(instance, blockState.trySetValue(SprinklerBlock.GOLDEN, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesMixin(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo info) {
        builder.add(SprinklerBlock.GOLDEN);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);

        GoldenCropUtil.setGoldenBlockState(world, pos, state, placer);
    }

    @Shadow
    public int getMaxAge() {
        return 0;
    }

    @Shadow
    public abstract int getAge(BlockState state);

    @Shadow
    public abstract BlockState getStateForAge(int age);

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void randomTickScheduleMixin(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo info) {
        if (CropGrowthUtil.isGrowingTimedCrop(state)) {
            CropGrowthUtil.scheduleGrowthTick(world, pos, state);
            info.cancel();
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
        super.tick(state, world, pos, random);

        if (CropGrowthUtil.getGrowthTicks(state) > 0) {
            int stages = CropGrowthUtil.getGrowthStages(world, pos, state, (CropBlock) (Object) this);
            if (stages > 0) {
                int age = Math.min(this.getAge(state) + stages, this.getMaxAge());
                world.setBlock(pos, getGrowthState(world, pos, state, age, this.getStateForAge(age)), Block.UPDATE_CLIENTS);
            }
            CropGrowthUtil.scheduleGrowthTick(world, pos, world.getBlockState(pos));
        } else {
            CropGrowthUtil.removeLastGrowthTime(world, pos);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onPlace(state, world, pos, oldState, notify);

        if (world instanceof ServerLevel serverWorld) {
            if (oldState.is(state.getBlock()) && this.getAge(state) > this.getAge(oldState)) {
                BlockState grownState = getGrowthState(world, pos, oldState, this.getAge(state), state);
                if (grownState != state) {
                    world.setBlock(pos, grownState, Block.UPDATE_CLIENTS);
                    return;
                }
            }
            if (!oldState.is(state.getBlock())) {
                CropGrowthUtil.removeLastGrowthTime(serverWorld, pos);
            }
            CropGrowthUtil.scheduleGrowthTick(serverWorld, pos, state);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel world, BlockPos pos, boolean moved) {
        super.affectNeighborsAfterRemoval(state, world, pos, moved);
        CropGrowthUtil.removeLastGrowthTime(world, pos);
    }
}
