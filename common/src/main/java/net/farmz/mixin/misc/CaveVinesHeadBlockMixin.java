package net.farmz.mixin.misc;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.FarmMain;
import net.farmz.block.GoldenCaveVinesBlock;
import net.farmz.block.SprinklerBlock;
import net.farmz.util.GoldenCropUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CaveVinesBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CaveVinesBlock.class)
public abstract class CaveVinesHeadBlockMixin extends GrowingPlantHeadBlock {

    public CaveVinesHeadBlockMixin(Properties settings, Direction growthDirection, VoxelShape outlineShape, boolean tickWater, double growthChance) {
        super(settings, growthDirection, outlineShape, tickWater, growthChance);
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CaveVinesBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void initMixin(CaveVinesBlock instance, BlockState blockState, Operation<Void> original) {
        original.call(instance, blockState.trySetValue(SprinklerBlock.GOLDEN, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesMixin(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo info) {
        builder.add(SprinklerBlock.GOLDEN);
    }

    @Inject(method = "getGrowIntoState", at = @At("HEAD"), cancellable = true)
    private void ageMixin(BlockState state, RandomSource random, CallbackInfoReturnable<BlockState> info) {
        if (state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN) && random.nextFloat() < 0.11f) {
            int age = Math.min(state.getValue(AGE) + random.nextInt(2) + 1, 25);
            info.setReturnValue(BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("glistering_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath())).defaultBlockState().setValue(GoldenCaveVinesBlock.AGE,age));
        }
    }

    @WrapOperation(method = "getGrowIntoState", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/GrowingPlantHeadBlock;getGrowIntoState(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState ageMixin(CaveVinesBlock instance, BlockState state, RandomSource random, Operation<BlockState> original) {
        return original.call(instance, state, random).trySetValue(SprinklerBlock.GOLDEN, state.getValue(SprinklerBlock.GOLDEN));
    }

    @WrapOperation(method = "performBonemeal", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean randomTickMixin(ServerLevel instance, BlockPos blockPos, BlockState state, int age, Operation<Boolean> original) {
        if (state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            return instance.setBlock(blockPos, BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("glistering_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath())).defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        return original.call(instance, blockPos, state, age);
    }

    @Inject(method = "updateBodyAfterConvertedFromHead", at = @At("RETURN"), cancellable = true)
    private void copyStateMixin(BlockState from, BlockState to, CallbackInfoReturnable<BlockState> info) {
        if (from.hasProperty(SprinklerBlock.GOLDEN)) {
            info.setReturnValue(info.getReturnValue().trySetValue(SprinklerBlock.GOLDEN, from.getValue(SprinklerBlock.GOLDEN)));
        }
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);

        GoldenCropUtil.setGoldenBlockState(world, pos, state, placer);
    }
}
