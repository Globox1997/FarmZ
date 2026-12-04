package net.farmz.mixin.misc;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.init.BlockInit;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GrowingPlantBlock.class)
public class AbstractPlantPartBlockMixin {

    @WrapOperation(method = "canSurvive", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z", ordinal = 1))
    private boolean canPlaceAtMixin(BlockState instance, Object block, Operation<Boolean> original) {
        if (instance.is(BlockInit.GLISTERING_CAVE_VINES) || instance.is(BlockInit.GLISTERING_CAVE_VINES_PLANT)) {
            if (block instanceof Block plantBlock && (plantBlock.defaultBlockState().is(Blocks.CAVE_VINES_PLANT) || plantBlock.defaultBlockState().is(Blocks.CAVE_VINES))) {
                return true;
            }
        }
        return original.call(instance, block);
    }
}
