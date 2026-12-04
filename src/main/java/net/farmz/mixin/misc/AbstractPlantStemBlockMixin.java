package net.farmz.mixin.misc;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.init.BlockInit;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(GrowingPlantHeadBlock.class)
public class AbstractPlantStemBlockMixin {

    @WrapOperation(method = "updateShape", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private boolean getStateForNeighborUpdateMixin(BlockState instance, Block block, Operation<Boolean> original) {
        if ((block == Blocks.CAVE_VINES || block == Blocks.CAVE_VINES_PLANT) && (instance.is(BlockInit.GLISTERING_CAVE_VINES) || instance.is(BlockInit.GLISTERING_CAVE_VINES_PLANT))) {
            return true;
        }
        return original.call(instance, block);
    }
}
