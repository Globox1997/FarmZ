package net.farmz.mixin;

import net.farmz.data.BiomeGrowthLoader;
import net.farmz.util.CropGrowthUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class AbstractBlockStateMixin {

    @Unique
    private static boolean scaledRandomTick = false;

    @Shadow
    protected abstract BlockState asState();

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    private void randomTickMixin(ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo info) {
        BlockState state = this.asState();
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
                            if (!currentState.is(state.getBlock()) || !currentState.isRandomlyTicking()) {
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
