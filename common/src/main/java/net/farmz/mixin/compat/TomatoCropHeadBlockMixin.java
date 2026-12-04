package net.farmz.mixin.compat;

import net.farmz.block.SprinklerBlock;
import net.farmz.compat.GoldenTomatoCropBodyBlock;
import net.farmz.compat.GoldenTomatoCropHeadBlock;
import net.farmz.init.CompatInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.satisfy.farm_and_charm.core.block.crops.TomatoCropBodyBlock;
import net.satisfy.farm_and_charm.core.block.crops.TomatoCropHeadBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TomatoCropHeadBlock.class)
public class TomatoCropHeadBlockMixin {

    @Shadow
    @Mutable
    @Final
    public static IntegerProperty AGE;

    @Inject(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 0), cancellable = true)
    private void randomTickMixin(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo info) {
        if (state.getValue(AGE) + 1 == this.getMaxAge() && state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            boolean supported = state.getValue(TomatoCropHeadBlock.SUPPORTED);
            BlockState goldenBody = CompatInit.GOLDEN_TOMATO_CROP_BODY.defaultBlockState().setValue(GoldenTomatoCropBodyBlock.AGE, 0).setValue(TomatoCropHeadBlock.SUPPORTED, supported);
            level.setBlock(pos, goldenBody, 2);
            BlockPos up = pos.above();
            BlockState goldenHead = CompatInit.GOLDEN_TOMATO_CROP.defaultBlockState().setValue(GoldenTomatoCropHeadBlock.AGE, 0).setValue(TomatoCropHeadBlock.SUPPORTED, supported);
            level.setBlockAndUpdate(up, goldenHead);
            info.cancel();
        }
    }

    @Inject(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 1), cancellable = true)
    private void randomTickTwoMixin(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo info) {
        if (state.getValue(AGE) + 1 == this.getMaxAge() && state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            BlockState goldenHead = CompatInit.GOLDEN_TOMATO_CROP.defaultBlockState();
            level.setBlockAndUpdate(pos, goldenHead);
            info.cancel();
        }
    }

    @Inject(method = "performBonemeal", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 0), cancellable = true)
    private void growMixin(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, CallbackInfo info) {
        if (state.getValue(AGE) + 1 == this.getMaxAge() && state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            boolean supported = state.getValue(TomatoCropHeadBlock.SUPPORTED);
            BlockState goldenBody = CompatInit.GOLDEN_TOMATO_CROP_BODY.defaultBlockState().setValue(GoldenTomatoCropBodyBlock.AGE, 0).setValue(TomatoCropHeadBlock.SUPPORTED, supported);
            level.setBlock(pos, goldenBody, 2);
            BlockPos up = pos.above();
            BlockState goldenHead = CompatInit.GOLDEN_TOMATO_CROP.defaultBlockState().setValue(GoldenTomatoCropHeadBlock.AGE, 0).setValue(TomatoCropHeadBlock.SUPPORTED, supported);
            level.setBlockAndUpdate(up, goldenHead);
            info.cancel();
        }
    }

    @Inject(method = "performBonemeal", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z", ordinal = 1), cancellable = true)
    private void growTwoMixin(ServerLevel level, RandomSource random, BlockPos pos, BlockState state, CallbackInfo info) {
        if (state.getValue(AGE) + 1 == this.getMaxAge() && state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            BlockState goldenHead = CompatInit.GOLDEN_TOMATO_CROP.defaultBlockState();
            level.setBlockAndUpdate(pos, goldenHead);
            info.cancel();
        }
    }

    @Shadow
    protected int getMaxAge() {
        return 4;
    }
}
