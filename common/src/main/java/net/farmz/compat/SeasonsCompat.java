package net.farmz.compat;

import net.farmz.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public class SeasonsCompat {

    public static final boolean isSereneSeasonsLoaded = Services.PLATFORM.isModLoaded("sereneseasons");

    public static float getGrowthMultiplier(ServerLevel world, BlockPos pos, BlockState state) {
        return 1.0F;
    }

    public static boolean canGrow(ServerLevel world, BlockPos pos, BlockState state) {
        if (isSereneSeasonsLoaded) {
            return SereneSeasonsCompat.canGrow(world, pos, state);
        }
        return true;
    }
}
