package net.farmz.mixin.misc;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.block.SprinklerBlock;
import net.farmz.init.BlockInit;
import net.farmz.util.GoldenCropUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChorusFlowerBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChorusFlowerBlock.class)
public abstract class ChorusFlowerBlockMixin extends Block {

    public ChorusFlowerBlockMixin(Properties settings) {
        super(settings);
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/ChorusFlowerBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void initMixin(ChorusFlowerBlock instance, BlockState blockState, Operation<Void> original) {
        original.call(instance, blockState.trySetValue(SprinklerBlock.GOLDEN, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesMixin(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo info) {
        builder.add(SprinklerBlock.GOLDEN);
    }

    @Unique
    private static boolean goldenFlowerGrown = false;

    @Inject(method = "randomTick", at = @At("HEAD"))
    private void randomTickHeadMixin(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo info) {
        goldenFlowerGrown = false;
    }

    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/ChorusFlowerBlock;placeGrownFlower(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;I)V"))
    private void randomTickMixin(ChorusFlowerBlock instance, Level world, BlockPos pos, int age, Operation<Void> original, BlockState state, ServerLevel serverWorld, BlockPos chorusFlowerPos, RandomSource random) {
        if (!goldenFlowerGrown && state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            goldenFlowerGrown = true;
            world.setBlock(pos, BlockInit.GOLDEN_CHORUS_FLOWER.defaultBlockState(), Block.UPDATE_CLIENTS);
            world.levelEvent(LevelEvent.SOUND_CHORUS_GROW, pos, 0);
        } else {
            original.call(instance, world, pos, age);
        }
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);

        GoldenCropUtil.setGoldenBlockState(world, pos, state, placer);
    }

}
