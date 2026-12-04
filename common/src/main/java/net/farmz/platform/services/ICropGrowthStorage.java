package net.farmz.platform.services;

import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.Map;

public interface ICropGrowthStorage {

    @Nullable
    Map<Long, Long> get(LevelChunk chunk);

    Map<Long, Long> getOrCreate(LevelChunk chunk);

    void remove(LevelChunk chunk);

}
