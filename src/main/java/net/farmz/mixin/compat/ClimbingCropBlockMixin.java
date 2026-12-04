package net.farmz.mixin.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.farmz.FarmMain;
import net.farmz.block.SprinklerBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.farm_and_charm.core.block.crops.ClimbingCropBlock;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClimbingCropBlock.class)
public abstract class ClimbingCropBlockMixin extends Block {

    @Shadow
    @Mutable
    @Final
    public static BooleanProperty SUPPORTED;

    public ClimbingCropBlockMixin(Properties settings) {
        super(settings);
    }

    @Shadow
    protected abstract IntegerProperty getAgeProperty();

    @Shadow
    protected abstract int getMaxAge();

    @Inject(method = "<init>", at = @At("TAIL"))
    private void initMixin(Properties settings, VoxelShape shape, CallbackInfo info) {
        this.registerDefaultState(this.defaultBlockState().trySetValue(SprinklerBlock.GOLDEN, false));
    }

    @Inject(method = "createBlockStateDefinition", at = @At("TAIL"))
    private void appendPropertiesMixin(StateDefinition.Builder<Block, BlockState> builder, CallbackInfo info) {
        builder.add(SprinklerBlock.GOLDEN);
    }

    @WrapOperation(method = "randomTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"))
    private boolean randomTickMixin(ServerLevel instance, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
        if (state.hasProperty(SprinklerBlock.GOLDEN) && state.getValue(SprinklerBlock.GOLDEN) && state.getValue(getAgeProperty()) == getMaxAge()) {
            String path = BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            Block block = BuiltInRegistries.BLOCK.get(FarmMain.identifierOf("golden_" + path));
            if (block.defaultBlockState().isAir()) {
                block = BuiltInRegistries.BLOCK.get(FarmMain.identifierOf("glistering_" + path));
            }
            if (!block.defaultBlockState().isAir()) {
                return original.call(instance, pos, block.defaultBlockState().trySetValue(SUPPORTED, state.getValue(SUPPORTED)), flags);
            }
        }
        return original.call(instance, pos, state, flags);
    }
}
