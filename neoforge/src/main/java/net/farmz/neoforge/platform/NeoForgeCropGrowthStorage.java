package net.farmz.neoforge.platform;

import com.mojang.serialization.Codec;
import net.farmz.platform.services.ICropGrowthStorage;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.attachment.AttachmentType;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class NeoForgeCropGrowthStorage implements ICropGrowthStorage {

    public static final AttachmentType<Map<Long, Long>> CROP_GROWTH_TIMES = AttachmentType.<Map<Long, Long>>builder(() -> new HashMap<>())
            .serialize(Codec.unboundedMap(Codec.STRING.xmap(Long::parseLong, String::valueOf), Codec.LONG).xmap(map -> (Map<Long, Long>) new HashMap<>(map), map -> map).fieldOf("crop_growth_times"))
            .build();

    @Override
    public @Nullable Map<Long, Long> get(LevelChunk chunk) {
        return chunk.getExistingDataOrNull(CROP_GROWTH_TIMES);
    }

    @Override
    public Map<Long, Long> getOrCreate(LevelChunk chunk) {
        return chunk.getData(CROP_GROWTH_TIMES);
    }

    @Override
    public void remove(LevelChunk chunk) {
        chunk.removeData(CROP_GROWTH_TIMES);
    }
}
