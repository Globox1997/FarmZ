package net.farmz.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.block.SprinklerBlock;
import net.farmz.block.entity.SprinklerBlockEntity;
import net.farmz.init.BlockInit;
import net.farmz.init.ConfigInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FarmBlock.class)
public abstract class FarmlandBlockMixin extends Block {

    public FarmlandBlockMixin(Properties settings) {
        super(settings);
    }

    @ModifyConstant(method = "isNearWater", constant = @Constant(intValue = -4), expect = 2)
    private static int isWaterNearbyMixin(int original) {
        if (ConfigInit.CONFIG.waterSourceRange > -1) {
            return -ConfigInit.CONFIG.waterSourceRange;
        }
        return original;
    }

    @ModifyConstant(method = "isNearWater", constant = @Constant(intValue = 4), expect = 2)
    private static int isWaterNearbyMixinTwo(int original) {
        if (ConfigInit.CONFIG.waterSourceRange > -1) {
            return ConfigInit.CONFIG.waterSourceRange;
        }
        return original;
    }

    @Inject(method = "randomTick", at = @At("HEAD"), cancellable = true)
    public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random, CallbackInfo info) {
        if (!world.isClientSide() && state.getValue(SprinklerBlock.WATERED) > 0) {
            world.setBlock(pos, state.setValue(SprinklerBlock.WATERED, state.getValue(SprinklerBlock.WATERED) - 1), Block.UPDATE_CLIENTS);
            info.cancel();
        }
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesMixin(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo info) {
        builder.add(SprinklerBlock.SPRINKLED);
        builder.add(SprinklerBlock.WATERED);
        builder.add(SprinklerBlock.EGG);
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/FarmBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void initMixin(FarmBlock instance, BlockState blockState, Operation<Void> original) {
        original.call(instance, blockState.setValue(SprinklerBlock.SPRINKLED, false).setValue(SprinklerBlock.WATERED, 0).setValue(SprinklerBlock.EGG, false));
    }

    @Inject(method = "isNearWater", at = @At("HEAD"), cancellable = true)
    private static void isWaterNearbyMixin(LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (world.getBlockState(pos).getValue(SprinklerBlock.SPRINKLED) || world.getBlockState(pos).getValue(SprinklerBlock.WATERED) > 0 || SprinklerBlockEntity.isInActiveSprinklerRange(world, pos)) {
            info.setReturnValue(true);
        }
    }

    @Inject(method = "canSurvive", at = @At(value = "RETURN"), cancellable = true)
    private void canPlaceAtMixin(BlockState state, LevelReader world, BlockPos pos, CallbackInfoReturnable<Boolean> info) {
        if (!info.getReturnValue() && world.getBlockState(pos.above()).is(BlockInit.BEETHUUT_EGG)) {
            info.setReturnValue(true);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.getItemInHand(hand).is(Items.EGG) && !state.getValue(SprinklerBlock.EGG)) {
            if (!world.isClientSide()) {
                world.setBlockAndUpdate(pos, state.setValue(SprinklerBlock.EGG, true));
                stack.consume(1, player);
            } else {
                player.makeSound(SoundEvents.CHICKEN_EGG);
            }
            return ItemInteractionResult.sidedSuccess(world.isClientSide());
        }
        return super.useItemOn(stack, state, world, pos, player, hand, hit);
    }

    @Override
    protected void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onPlace(state, world, pos, oldState, notify);

        if (!world.isClientSide() && !oldState.is(state.getBlock()) && !state.getValue(SprinklerBlock.SPRINKLED) && SprinklerBlockEntity.isInActiveSprinklerRange(world, pos)) {
            world.setBlock(pos, state.setValue(SprinklerBlock.SPRINKLED, true).setValue(FarmBlock.MOISTURE, 7), Block.UPDATE_CLIENTS);
        }
    }
}
