package net.farmz.fabric.platform;

import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.farmz.FarmMain;
import net.farmz.platform.services.ICropGrowthStorage;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public class FabricCropGrowthStorage implements ICropGrowthStorage {

    public static final AttachmentType<Map<Long, Long>> CROP_GROWTH_TIMES = AttachmentRegistry.<Map<Long, Long>>builder()
            .persistent(Codec.unboundedMap(Codec.STRING.xmap(Long::parseLong, String::valueOf), Codec.LONG).xmap(map -> (Map<Long, Long>) new HashMap<>(map), map -> map))
            .buildAndRegister(FarmMain.identifierOf("crop_growth_times"));

    public static void init() {
    }

    @Override
    public @Nullable Map<Long, Long> get(LevelChunk chunk) {
        return chunk.getAttached(CROP_GROWTH_TIMES);
    }

    @Override
    public Map<Long, Long> getOrCreate(LevelChunk chunk) {
        return chunk.getAttachedOrCreate(CROP_GROWTH_TIMES, HashMap::new);
    }

    @Override
    public void remove(LevelChunk chunk) {
        chunk.removeAttached(CROP_GROWTH_TIMES);
    }
}
