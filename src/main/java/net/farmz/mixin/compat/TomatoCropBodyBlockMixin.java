package net.farmz.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.block.SprinklerBlock;
import net.farmz.compat.GoldenTomatoCropBodyBlock;
import net.farmz.init.CompatInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.farm_and_charm.core.block.crops.TomatoCropBodyBlock;
import net.satisfy.farm_and_charm.core.block.crops.TomatoCropHeadBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TomatoCropBodyBlock.class)
public class TomatoCropBodyBlockMixin {

    @WrapOperation(method = "performBonemeal", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z", ordinal = 0))
    private boolean growBodyGoldenBodyMixin(ServerLevel level, BlockPos headPos, BlockState bodyAtHead, int flags, Operation<Boolean> original, ServerLevel levelOuter, RandomSource random, BlockPos pos, BlockState state) {
        if (state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            boolean supported = bodyAtHead.hasProperty(TomatoCropHeadBlock.SUPPORTED) && bodyAtHead.getValue(TomatoCropHeadBlock.SUPPORTED);
            BlockState goldenBody = CompatInit.GOLDEN_TOMATO_CROP_BODY.defaultBlockState().setValue(GoldenTomatoCropBodyBlock.AGE, 0).setValue(TomatoCropBodyBlock.SUPPORTED, supported);
            return original.call(level, headPos, goldenBody, flags);
        }
        return original.call(level, headPos, bodyAtHead, flags);
    }
}
