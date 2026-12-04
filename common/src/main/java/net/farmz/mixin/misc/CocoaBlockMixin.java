package net.farmz.mixin.misc;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.FarmMain;
import net.farmz.block.SprinklerBlock;
import net.farmz.util.GoldenCropUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CocoaBlock.class)
public abstract class CocoaBlockMixin extends HorizontalDirectionalBlock{

    public CocoaBlockMixin(Properties settings) {
        super(settings);
    }

    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/CocoaBlock;registerDefaultState(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private void initMixin(CocoaBlock instance, BlockState blockState, Operation<Void> original) {
        original.call(instance, blockState.trySetValue(SprinklerBlock.GOLDEN, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesMixin(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo info) {
        builder.add(SprinklerBlock.GOLDEN);
    }

    @WrapOperation(method = {"performBonemeal", "randomTick"}, at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean randomTickMixin(ServerLevel instance, BlockPos blockPos, BlockState state, int age, Operation<Boolean> original) {
        if (state.getValue(CocoaBlock.AGE) == CocoaBlock.MAX_AGE && state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN)) {
            return instance.setBlock(blockPos, BuiltInRegistries.BLOCK.getValue(FarmMain.identifierOf("golden_" + BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath())).defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, state.getValue(HorizontalDirectionalBlock.FACING)), Block.UPDATE_CLIENTS);
        }
        return original.call(instance, blockPos, state, age);
    }

    @Override
    public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
        super.setPlacedBy(world, pos, state, placer, itemStack);

        GoldenCropUtil.setGoldenBlockState(world, pos, state, placer);
    }
}
