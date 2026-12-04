package net.farmz.block.entity;

import net.farmz.block.SprinklerBlock;
import net.farmz.init.BlockInit;
import net.farmz.init.ParticleInit;
import net.farmz.init.SoundInit;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FarmlandBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class SprinklerBlockEntity extends BlockEntity {

    private double rotation;
    private double lastRotation;

    public SprinklerBlockEntity(BlockPos pos, BlockState state) {
        super(BlockInit.SPRINKLER_ENTITY, pos, state);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.rotation = input.getDoubleOr("Rotation", 0.0D);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putDouble("Rotation", this.rotation);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);

        if (this.getLevel() != null && !this.getLevel().isClientSide() && this.hasPowerAndWater(state)) {
            sprinkle(this.getLevel(), pos, false);
        }
    }

    public static void clientTick(Level world, BlockPos pos, BlockState state, SprinklerBlockEntity blockEntity) {
        blockEntity.setLastRotation(blockEntity.getRotation());
        if (blockEntity.hasPowerAndWater(state)) {
            blockEntity.setRotation(blockEntity.getRotation() + 0.1D);
            for (int i = 0; i < 4; i++) {

                double angleRadians = blockEntity.getRotation() + i * 90 * 0.0174532F;

                // Calculate x and z coordinates
                double x = 0.5D * Math.cos(-angleRadians);
                double z = 0.5D * Math.sin(-angleRadians);

                double particleX = (double) pos.getX() + 0.5D + x;
                double particleZ = (double) pos.getZ() + 0.5D + z;

                double centerToParticleX = particleX - ((double) pos.getX() + 0.5D);
                double centerToParticleZ = particleZ - ((double) pos.getZ() + 0.5D);

                // Set the particle position
                double e = centerToParticleX;
                double f = centerToParticleZ;

                world.addParticle(ParticleInit.SPRINKLER_PARTICLE, (double) pos.getX() + 0.5D + x, (double) pos.getY() + 0.9f, (double) pos.getZ() + 0.5D + z, e * 30, 60.0D, f * 30);
            }
        }
    }

    public static void serverTick(Level world, BlockPos pos, BlockState state, SprinklerBlockEntity blockEntity) {
        if (blockEntity.hasPowerAndWater(state)) {
            if (world.getGameTime() % 50 == 0) {
                sprinkle(world, pos, true);
            }
            if (world.getGameTime() % 11 == 0) {
                world.playSeededSound(null, pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D, SoundInit.SPRINKLER_EVENT, SoundSource.BLOCKS, 0.5f, 0.9f + world.getRandom().nextFloat() * 0.2f, world.getRandom().nextLong());
            }
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        this.sendUpdate();
    }

    private void sendUpdate() {
        if (this.getLevel() != null) {
            BlockState state = this.getLevel().getBlockState(this.getBlockPos());
            this.getLevel().sendBlockUpdated(this.getBlockPos(), state, state, 3);
        }
    }

    public boolean hasPowerAndWater(BlockState state) {
        return state.getValue(SprinklerBlock.WATER) && state.getValue(SprinklerBlock.POWERED);
    }

    public double getRotation() {
        return this.rotation;
    }

    public void setRotation(double rotation) {
        this.rotation = rotation;
    }

    public double getLastRotation() {
        return this.lastRotation;
    }

    public void setLastRotation(double lastRotation) {
        this.lastRotation = lastRotation;
    }

    public static void sprinkle(Level world, BlockPos pos, boolean sprinkle) {
        for (int i = -4; i < 5; i++) {
            for (int u = -4; u < 5; u++) {
                if (sprinkle && world.getRandom().nextFloat() < 0.3F) {
                    continue;
                }
                BlockPos checkPos = pos.offset(u, -1, i);
                BlockState state = world.getBlockState(checkPos);
                if (state.getBlock() instanceof FarmlandBlock farmlandBlock) {
                    if (sprinkle) {
                        int moisture = world.getBlockState(checkPos).getValue(FarmlandBlock.MOISTURE);
                        if (moisture < 7 || !state.getValue(SprinklerBlock.SPRINKLED)) {
                            state = state.setValue(FarmlandBlock.MOISTURE, Math.min(state.getValue(FarmlandBlock.MOISTURE) + 1, 7));
                            world.setBlock(checkPos, state.setValue(SprinklerBlock.SPRINKLED, sprinkle), Block.UPDATE_CLIENTS);
                        }
                    } else if (state.getValue(SprinklerBlock.SPRINKLED) && !isSprinkledByOther(world, checkPos, pos)) {
                        world.setBlock(checkPos, state.setValue(SprinklerBlock.SPRINKLED, false), Block.UPDATE_CLIENTS);
                    }
                }
            }
        }
    }

    public static boolean isInActiveSprinklerRange(LevelReader world, BlockPos farmlandPos) {
        return isSprinkledByOther(world, farmlandPos, null);
    }

    private static boolean isSprinkledByOther(LevelReader world, BlockPos farmlandPos, BlockPos sprinklerPos) {
        for (int i = -4; i < 5; i++) {
            for (int u = -4; u < 5; u++) {
                BlockPos otherPos = farmlandPos.offset(u, 1, i);
                if (otherPos.equals(sprinklerPos)) {
                    continue;
                }
                BlockState otherState = world.getBlockState(otherPos);
                if (otherState.is(BlockInit.SPRINKLER) && otherState.getValue(SprinklerBlock.WATER) && otherState.getValue(SprinklerBlock.POWERED)) {
                    return true;
                }
            }
        }
        return false;
    }

}
