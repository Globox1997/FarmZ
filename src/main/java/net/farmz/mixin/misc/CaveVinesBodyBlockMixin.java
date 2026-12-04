package net.farmz.mixin.misc;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.FarmMain;
import net.farmz.block.SprinklerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CaveVinesPlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CaveVinesPlantBlock.class)
public class CaveVinesBodyBlockMixin {

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CaveVinesPlantBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void initMixin(CaveVinesPlantBlock instance, BlockState blockState, Operation<Void> original) {
        original.call(instance, blockState.trySetValue(SprinklerBlock.GOLDEN, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesMixin(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo info) {
        builder.add(SprinklerBlock.GOLDEN);
    }

    @Inject(method = "updateHeadAfterConvertedFromBody", at = @At("RETURN"), cancellable = true)
    private void copyStateMixin(BlockState from, BlockState to, CallbackInfoReturnable<BlockState> info) {
        if (from.hasProperty(SprinklerBlock.GOLDEN)) {
            info.setReturnValue(info.getReturnValue().trySetValue(SprinklerBlock.GOLDEN, from.getValue(SprinklerBlock.GOLDEN)));
        }
    }

    @WrapOperation(method = "performBonemeal", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean randomTickMixin(ServerLevel instance, BlockPos blockPos, BlockState state, int age, Operation<Boolean> original) {
        if (state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            return instance.setBlock(blockPos, BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("glistering_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath())).defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        return original.call(instance, blockPos, state, age);
    }

}
