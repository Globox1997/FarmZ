package net.farmz.item;

import net.farmz.block.SprinklerBlock;
import net.farmz.init.SoundInit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class WateringCan extends Item {

    private final int size;

    public WateringCan(Properties settings, int size) {
        super(settings);
        this.size = size;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level world = context.getLevel();
        if (player == null) {
            return InteractionResult.PASS;
        }
        if (context.getItemInHand().getDamageValue() > 0) {
            BlockHitResult blockHitResult = getPlayerPOVHitResult(world, player, ClipContext.Fluid.SOURCE_ONLY);
            if (blockHitResult.getType() == HitResult.Type.BLOCK) {
                BlockPos blockPos = blockHitResult.getBlockPos();
                if (!world.mayInteract(player, blockPos)) {
                    return InteractionResult.CONSUME;
                }

                if (world.getFluidState(blockPos).is(FluidTags.WATER)) {
                    world.playSound(player, player.getX(), player.getY(), player.getZ(), SoundEvents.BUCKET_FILL, SoundSource.NEUTRAL, 1.0F, 1.0F);
                    world.gameEvent(player, GameEvent.FLUID_PICKUP, blockPos);
                    if (!world.isClientSide()) {
                        context.getItemInHand().setDamageValue(0);
                    }
                    return InteractionResult.sidedSuccess(world.isClientSide());
                }
            }
        }
        if (context.getItemInHand().getDamageValue() == context.getItemInHand().getMaxDamage()) {
            return InteractionResult.CONSUME;
        }

        if (!(world.getBlockState(context.getClickedPos()).getBlock() instanceof FarmBlock) && !(world.getBlockState(context.getClickedPos()).getBlock() instanceof CropBlock)) {
            return InteractionResult.CONSUME;
        }
        BlockPos pos = context.getClickedPos();
        if (world.getBlockState(context.getClickedPos()).getBlock() instanceof CropBlock) {
            pos = pos.below();
        }

        world.playSound(player, pos, SoundInit.WATERING_CAN, SoundSource.BLOCKS, 1.0f, 1.0f);
        if (!world.isClientSide()) {
            for (int i = -this.size; i <= this.size; i++) {
                for (int u = -this.size; u <= this.size; u++) {
                    for (int y = -1; y <= 1; y++) {
                        BlockPos checkPos = pos.offset(u, y, i);
                        if (world.getBlockState(checkPos).getBlock() instanceof FarmBlock) {
                            world.setBlock(checkPos, world.getBlockState(checkPos).setValue(SprinklerBlock.WATERED, 7).setValue(FarmBlock.MOISTURE, 7), Block.UPDATE_CLIENTS);
                        }
                    }
                }
            }

            if (context.getItemInHand().getDamageValue() == context.getItemInHand().getMaxDamage() - 1) {
                context.getItemInHand().setDamageValue(context.getItemInHand().getMaxDamage());
            } else {
                context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
            }
        } else {
            for (int i = -this.size; i <= this.size; i++) {
                for (int u = -this.size; u <= this.size; u++) {
                    for (int y = -1; y <= 1; y++) {
                        BlockPos particlePos = pos.offset(u, y, i);
                        if (world.getBlockState(particlePos).getBlock() instanceof FarmBlock) {
                            for (int o = 0; o < 9; o++) {
                                world.addParticle(ParticleTypes.DRIPPING_WATER, particlePos.getX() + world.getRandom().nextFloat(), particlePos.getY() + 0.91, particlePos.getZ() + world.getRandom().nextFloat(), 0D, 0D, 0D);
                            }
                        }
                    }
                }
            }
        }
        return InteractionResult.SUCCESS;
    }

}
