package net.farmz.util;

import net.farmz.compat.FarmAndCharmCompat;
import net.farmz.compat.SeasonsCompat;
import net.farmz.data.BiomeGrowthLoader;
import net.farmz.data.CropGrowthLoader;
import net.farmz.init.AttachmentInit;
import net.farmz.init.ConfigInit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.HashMap;
import java.util.Map;

public class CropGrowthUtil {

    public static int getGrowthTicks(BlockState state) {
        if (!ConfigInit.CONFIG.timedCropGrowth) {
            return 0;
        }
        return CropGrowthLoader.CROP_GROWTH_TICKS.getOrDefault(state.getBlock(), 0);
    }

    public static boolean isGrowingTimedCrop(BlockState state) {
        return state.getBlock() instanceof CropBlock cropBlock && !cropBlock.isMaxAge(state) && getGrowthTicks(state) > 0;
    }

    public static int getGrowthStages(ServerLevel world, BlockPos pos, BlockState state, CropBlock cropBlock) {
        long time = world.getGameTime();
        Long lastGrowthTime = getLastGrowthTime(world, pos);
        float multiplier = getGrowthMultiplier(world, pos, state);
        if (lastGrowthTime == null || multiplier <= 0.0F || world.getGameRules().getInt(GameRules.RULE_RANDOMTICKING) <= 0 || world.getRawBrightness(pos, 0) < 9) {
            setLastGrowthTime(world, pos, time);
            return 0;
        }
        int stageTicks = getStageTicks(state, cropBlock, multiplier);
        int stages = (int) Math.min((time - lastGrowthTime) / stageTicks, cropBlock.getMaxAge() - cropBlock.getAge(state));
        if (stages <= 0) {
            return 0;
        }
        if (!ConfigInit.CONFIG.timedCropGrowthCatchUp) {
            stages = 1;
        }

        int grownStages = 0;
        for (int i = 0; i < stages; i++) {
            if (SeasonsCompat.canGrow(world, pos, state)) {
                grownStages++;
            }
            if (!world.getBlockState(pos).is(state.getBlock())) {
                return 0;
            }
        }
        setLastGrowthTime(world, pos, ConfigInit.CONFIG.timedCropGrowthCatchUp ? lastGrowthTime + (long) stages * stageTicks : time);
        return grownStages;
    }

    public static void scheduleGrowthTick(ServerLevel world, BlockPos pos, BlockState state) {
        if (state.getBlock() instanceof CropBlock cropBlock && getGrowthTicks(state) > 0) {
            if (cropBlock.isMaxAge(state)) {
                removeLastGrowthTime(world, pos);
            } else if (!world.getBlockTicks().hasScheduledTick(pos, cropBlock)) {
                long time = world.getGameTime();
                Long lastGrowthTime = getLastGrowthTime(world, pos);
                if (lastGrowthTime == null) {
                    lastGrowthTime = time;
                    setLastGrowthTime(world, pos, time);
                }
                int stageTicks = getStageTicks(state, cropBlock, getGrowthMultiplier(world, pos, state));
                world.scheduleTick(pos, cropBlock, (int) Mth.clamp(lastGrowthTime + stageTicks - time, 1L, stageTicks));
            }
        }
    }

    private static float getGrowthMultiplier(ServerLevel world, BlockPos pos, BlockState state) {
        float multiplier = SeasonsCompat.getGrowthMultiplier(world, pos, state) * FarmAndCharmCompat.getRainGrowthMultiplier(world, pos) * BiomeGrowthLoader.getGrowthMultiplier(world, pos, state);
        BlockState soilState = world.getBlockState(pos.below());
        if (soilState.is(Blocks.FARMLAND) && soilState.getValue(FarmBlock.MOISTURE) <= 0) {
            multiplier *= ConfigInit.CONFIG.dryFarmlandGrowthMultiplier;
        }
        return multiplier;
    }

    private static int getStageTicks(BlockState state, CropBlock cropBlock, float multiplier) {
        int stageTicks = Math.max(1, getGrowthTicks(state) / Math.max(1, cropBlock.getMaxAge()));
        if (multiplier > 0.0F) {
            stageTicks = Math.max(1, Math.round(stageTicks / multiplier));
        }
        return stageTicks;
    }

    private static Long getLastGrowthTime(ServerLevel world, BlockPos pos) {
        Map<Long, Long> growthTimes = world.getChunkAt(pos).getAttached(AttachmentInit.CROP_GROWTH_TIMES);
        return growthTimes != null ? growthTimes.get(pos.asLong()) : null;
    }

    private static void setLastGrowthTime(ServerLevel world, BlockPos pos, long time) {
        LevelChunk chunk = world.getChunkAt(pos);
        chunk.getAttachedOrCreate(AttachmentInit.CROP_GROWTH_TIMES, HashMap::new).put(pos.asLong(), time);
        chunk.setUnsaved(true);
    }

    public static void removeLastGrowthTime(ServerLevel world, BlockPos pos) {
        LevelChunk chunk = world.getChunkAt(pos);
        Map<Long, Long> growthTimes = chunk.getAttached(AttachmentInit.CROP_GROWTH_TIMES);
        if (growthTimes != null && growthTimes.remove(pos.asLong()) != null) {
            if (growthTimes.isEmpty()) {
                chunk.removeAttached(AttachmentInit.CROP_GROWTH_TIMES);
            }
            chunk.setUnsaved(true);
        }
    }
}
