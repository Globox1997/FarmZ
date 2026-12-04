package net.farmz.mixin.misc;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ChorusFlowerBlock.class)
public interface ChorusFlowerBlockInvoker {

    @Invoker("<init>")
    static ChorusFlowerBlock farmz$create(Block plant, BlockBehaviour.Properties properties) {
        throw new AssertionError();
    }
}
