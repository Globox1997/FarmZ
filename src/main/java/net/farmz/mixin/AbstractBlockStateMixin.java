package net.farmz.mixin;

import net.farmz.data.BiomeGrowthLoader;
import net.farmz.util.CropGrowthUtil;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractBlock.AbstractBlockState.class)
public abstract class AbstractBlockStateMixin {

    @Unique
    private static boolean scaledRandomTick = false;

    @Shadow
    protected abstract BlockState asBlockState();

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void randomTickMixin(ServerWorld world, BlockPos pos, Random random, CallbackInfo info) {
        BlockState state = this.asBlockState();
        if (CropGrowthUtil.isGrowingTimedCrop(state)) {
            CropGrowthUtil.scheduleGrowthTick(world, pos, state);
            info.cancel();
        } else if (!scaledRandomTick) {
            float multiplier = BiomeGrowthLoader.getRandomTickMultiplier(world, pos, state);
            if (multiplier != 1.0F) {
                int ticks = (int) multiplier;
                if (random.nextFloat() < multiplier - ticks) {
                    ticks++;
                }
                if (ticks != 1) {
                    info.cancel();
                    scaledRandomTick = true;
                    try {
                        for (int i = 0; i < ticks; i++) {
                            BlockState currentState = world.getBlockState(pos);
                            if (!currentState.isOf(state.getBlock()) || !currentState.hasRandomTicks()) {
                                break;
                            }
                            currentState.randomTick(world, pos, random);
                        }
                    } finally {
                        scaledRandomTick = false;
                    }
                }
            }
        }
    }
}
