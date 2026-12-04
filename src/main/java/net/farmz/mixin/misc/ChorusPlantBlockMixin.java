package net.farmz.mixin.misc;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.init.BlockInit;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChorusPlantBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ChorusPlantBlock.class)
public abstract class ChorusPlantBlockMixin extends PipeBlock {

    public ChorusPlantBlockMixin(float radius, Properties settings) {
        super(radius, settings);
    }

    @WrapOperation(method = "getStateWithConnections", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z"))
    private static boolean withConnectionPropertiesMixin(BlockState instance, Block block, Operation<Boolean> original) {
        if (instance.is(BlockInit.GOLDEN_CHORUS_FLOWER)) {
            return true;
        }
        return original.call(instance, block);
    }

    @WrapOperation(method = "updateShape", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z", ordinal = 1))
    private boolean getStateForNeighborUpdateMixin(BlockState instance, Block block, Operation<Boolean> original) {
        if (instance.is(BlockInit.GOLDEN_CHORUS_FLOWER)) {
            return true;
        }
        return original.call(instance, block);
    }

}
