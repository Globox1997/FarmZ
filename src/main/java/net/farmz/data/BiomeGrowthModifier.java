package net.farmz.data;

import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class BiomeGrowthModifier {

    private final Set<ResourceLocation> biomes;
    private final List<TagKey<Biome>> biomeTags;
    private final Set<ResourceLocation> dimensions;
    private final float minTemperature;
    private final float maxTemperature;
    private final float minDownfall;
    private final float maxDownfall;
    private final float multiplier;
    private final Map<Block, Float> crops;
    private final Map<TagKey<Block>, Float> cropTags;

    public BiomeGrowthModifier(Set<ResourceLocation> biomes, List<TagKey<Biome>> biomeTags, Set<ResourceLocation> dimensions, float minTemperature, float maxTemperature, float minDownfall, float maxDownfall,
                               float multiplier, Map<Block, Float> crops, Map<TagKey<Block>, Float> cropTags) {
        this.biomes = biomes;
        this.biomeTags = biomeTags;
        this.dimensions = dimensions;
        this.minTemperature = minTemperature;
        this.maxTemperature = maxTemperature;
        this.minDownfall = minDownfall;
        this.maxDownfall = maxDownfall;
        this.multiplier = multiplier;
        this.crops = crops;
        this.cropTags = cropTags;
    }

    public boolean matches(ResourceLocation dimension, Holder<Biome> biome, float downfall) {
        if (!this.dimensions.isEmpty() && !this.dimensions.contains(dimension)) {
            return false;
        }
        if (!this.biomes.isEmpty() || !this.biomeTags.isEmpty()) {
            boolean matchesBiome = biome.unwrapKey().map(key -> this.biomes.contains(key.location())).orElse(false);
            if (!matchesBiome && this.biomeTags.stream().noneMatch(biome::is)) {
                return false;
            }
        }
        float temperature = biome.value().getBaseTemperature();
        if (temperature < this.minTemperature || temperature > this.maxTemperature) {
            return false;
        }
        if (this.hasDownfallCondition()) {
            return downfall >= this.minDownfall && downfall <= this.maxDownfall;
        }
        return true;
    }

    public boolean hasDownfallCondition() {
        return this.minDownfall != Float.NEGATIVE_INFINITY || this.maxDownfall != Float.POSITIVE_INFINITY;
    }

    public boolean listsCrop(BlockState state) {
        return this.crops.containsKey(state.getBlock()) || this.cropTags.keySet().stream().anyMatch(state::is);
    }

    public float getMultiplier(BlockState state) {
        Float cropMultiplier = this.crops.get(state.getBlock());
        if (cropMultiplier != null) {
            return cropMultiplier;
        }
        for (Map.Entry<TagKey<Block>, Float> entry : this.cropTags.entrySet()) {
            if (state.is(entry.getKey())) {
                return entry.getValue();
            }
        }
        return this.multiplier;
    }
}
