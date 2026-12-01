package net.farmz.data;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;
import net.minecraft.world.biome.Biome;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class BiomeGrowthModifier {

    private final Set<Identifier> biomes;
    private final List<TagKey<Biome>> biomeTags;
    private final Set<Identifier> dimensions;
    private final float minTemperature;
    private final float maxTemperature;
    private final float minDownfall;
    private final float maxDownfall;
    private final float multiplier;
    private final Map<Block, Float> crops;
    private final Map<TagKey<Block>, Float> cropTags;

    public BiomeGrowthModifier(Set<Identifier> biomes, List<TagKey<Biome>> biomeTags, Set<Identifier> dimensions, float minTemperature, float maxTemperature, float minDownfall, float maxDownfall,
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

    public boolean matches(Identifier dimension, RegistryEntry<Biome> biome, float downfall) {
        if (!this.dimensions.isEmpty() && !this.dimensions.contains(dimension)) {
            return false;
        }
        if (!this.biomes.isEmpty() || !this.biomeTags.isEmpty()) {
            boolean matchesBiome = biome.getKey().map(key -> this.biomes.contains(key.getValue())).orElse(false);
            if (!matchesBiome && this.biomeTags.stream().noneMatch(biome::isIn)) {
                return false;
            }
        }
        float temperature = biome.value().getTemperature();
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
        return this.crops.containsKey(state.getBlock()) || this.cropTags.keySet().stream().anyMatch(state::isIn);
    }

    public float getMultiplier(BlockState state) {
        Float cropMultiplier = this.crops.get(state.getBlock());
        if (cropMultiplier != null) {
            return cropMultiplier;
        }
        for (Map.Entry<TagKey<Block>, Float> entry : this.cropTags.entrySet()) {
            if (state.isIn(entry.getKey())) {
                return entry.getValue();
            }
        }
        return this.multiplier;
    }
}
