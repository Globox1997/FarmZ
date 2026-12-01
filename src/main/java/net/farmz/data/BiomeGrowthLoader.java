package net.farmz.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.farmz.FarmMain;
import net.farmz.init.ConfigInit;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.CropBlock;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BiomeGrowthLoader implements SimpleSynchronousResourceReloadListener {

    public static final List<BiomeGrowthModifier> BIOME_GROWTH_MODIFIERS = new ArrayList<>();

    private static final Map<CacheKey, Float> MULTIPLIER_CACHE = new HashMap<>();
    private static final Map<RegistryKey<Biome>, Float> DOWNFALL_CACHE = new HashMap<>();
    private static final Map<Block, Boolean> LISTED_CACHE = new HashMap<>();

    @Override
    public Identifier getFabricId() {
        return FarmMain.identifierOf("biome_growth_loader");
    }

    @Override
    public void reload(ResourceManager resourceManager) {
        List<BiomeGrowthModifier> biomeGrowthModifiers = new ArrayList<>();

        resourceManager.findAllResources("biome_growth", id -> id.getPath().endsWith(".json")).forEach((id, resources) -> {
            List<BiomeGrowthModifier> fileModifiers = new ArrayList<>();
            for (Resource resource : resources) {
                try (InputStream stream = resource.getInputStream()) {
                    JsonObject json = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();
                    if (json.has("replace") && json.get("replace").getAsBoolean()) {
                        fileModifiers.clear();
                    }
                    fileModifiers.add(parseModifier(id, json));
                } catch (Exception e) {
                    FarmLoader.LOGGER.error("Failed to load biome growth file {} from {}: {}", id, resource.getPackId(), e.toString());
                }
            }
            biomeGrowthModifiers.addAll(fileModifiers);
        });

        BIOME_GROWTH_MODIFIERS.clear();
        BIOME_GROWTH_MODIFIERS.addAll(biomeGrowthModifiers);
        clearCache();
    }

    public static void clearCache() {
        MULTIPLIER_CACHE.clear();
        DOWNFALL_CACHE.clear();
        LISTED_CACHE.clear();
    }

    public static float getRandomTickMultiplier(ServerWorld world, BlockPos pos, BlockState state) {
        if (!ConfigInit.CONFIG.biomeGrowthAffectsRandomTickCrops || BIOME_GROWTH_MODIFIERS.isEmpty()) {
            return 1.0F;
        }
        if (state.getBlock() instanceof CropBlock cropBlock) {
            if (cropBlock.isMature(state)) {
                return 1.0F;
            }
        } else if (!LISTED_CACHE.computeIfAbsent(state.getBlock(), block -> BIOME_GROWTH_MODIFIERS.stream().anyMatch(modifier -> modifier.listsCrop(state)))) {
            return 1.0F;
        }
        return getGrowthMultiplier(world, pos, state);
    }

    public static float getGrowthMultiplier(ServerWorld world, BlockPos pos, BlockState state) {
        if (BIOME_GROWTH_MODIFIERS.isEmpty()) {
            return 1.0F;
        }
        RegistryEntry<Biome> biome = world.getBiome(pos);
        if (biome.getKey().isEmpty()) {
            return computeGrowthMultiplier(world, biome, state);
        }
        return MULTIPLIER_CACHE.computeIfAbsent(new CacheKey(world.getRegistryKey(), biome.getKey().get(), state.getBlock()), key -> computeGrowthMultiplier(world, biome, state));
    }

    private static float computeGrowthMultiplier(ServerWorld world, RegistryEntry<Biome> biome, BlockState state) {
        float multiplier = 1.0F;
        float downfall = Float.NaN;
        boolean isCrop = state.getBlock() instanceof CropBlock;
        for (BiomeGrowthModifier modifier : BIOME_GROWTH_MODIFIERS) {
            if (!isCrop && !modifier.listsCrop(state)) {
                continue;
            }
            if (modifier.hasDownfallCondition() && Float.isNaN(downfall)) {
                downfall = getDownfall(world, biome);
            }
            if (modifier.matches(world.getRegistryKey().getValue(), biome, downfall)) {
                multiplier *= modifier.getMultiplier(state);
            }
        }
        return multiplier;
    }

    private static float getDownfall(ServerWorld world, RegistryEntry<Biome> biome) {
        if (biome.getKey().isPresent() && DOWNFALL_CACHE.containsKey(biome.getKey().get())) {
            return DOWNFALL_CACHE.get(biome.getKey().get());
        }
        float downfall = Biome.NETWORK_CODEC.encodeStart(world.getRegistryManager().getOps(JsonOps.INSTANCE), biome.value()).result()
                .filter(JsonElement::isJsonObject).map(json -> json.getAsJsonObject().get("downfall")).map(JsonElement::getAsFloat).orElse(Float.NaN);
        biome.getKey().ifPresent(key -> DOWNFALL_CACHE.put(key, downfall));
        return downfall;
    }

    private static BiomeGrowthModifier parseModifier(Identifier fileId, JsonObject json) {
        Set<Identifier> biomes = new HashSet<>();
        List<TagKey<Biome>> biomeTags = new ArrayList<>();
        if (json.has("biomes")) {
            for (JsonElement element : json.getAsJsonArray("biomes")) {
                String biome = element.getAsString();
                if (biome.startsWith("#")) {
                    biomeTags.add(TagKey.of(RegistryKeys.BIOME, Identifier.of(biome.substring(1))));
                } else {
                    biomes.add(Identifier.of(biome));
                }
            }
        }

        Set<Identifier> dimensions = new HashSet<>();
        if (json.has("dimensions")) {
            for (JsonElement element : json.getAsJsonArray("dimensions")) {
                dimensions.add(Identifier.of(element.getAsString()));
            }
        }

        float[] temperature = {Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY};
        float[] downfall = {Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY};
        if (json.has("conditions")) {
            JsonObject conditions = json.getAsJsonObject("conditions");
            parseRange(conditions, "temperature", temperature);
            parseRange(conditions, "downfall", downfall);
        }

        float multiplier = json.has("multiplier") ? parseMultiplier(fileId, "multiplier", json.get("multiplier")) : 1.0F;

        Map<Block, Float> crops = new HashMap<>();
        Map<TagKey<Block>, Float> cropTags = new LinkedHashMap<>();
        if (json.has("crops")) {
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject("crops").entrySet()) {
                String key = entry.getKey();
                float cropMultiplier = parseMultiplier(fileId, key, entry.getValue());
                if (key.startsWith("#")) {
                    cropTags.put(TagKey.of(RegistryKeys.BLOCK, Identifier.of(key.substring(1))), cropMultiplier);
                } else if (Registries.BLOCK.containsId(Identifier.of(key))) {
                    crops.put(Registries.BLOCK.get(Identifier.of(key)), cropMultiplier);
                } else {
                    FarmLoader.LOGGER.warn("Biome growth file {} references unknown block: {}, skipping.", fileId, key);
                }
            }
        }

        return new BiomeGrowthModifier(biomes, biomeTags, dimensions, temperature[0], temperature[1], downfall[0], downfall[1], multiplier, crops, cropTags);
    }

    private static void parseRange(JsonObject conditions, String key, float[] range) {
        if (conditions.has(key)) {
            JsonObject object = conditions.getAsJsonObject(key);
            if (object.has("min")) {
                range[0] = object.get("min").getAsFloat();
            }
            if (object.has("max")) {
                range[1] = object.get("max").getAsFloat();
            }
        }
    }

    private static float parseMultiplier(Identifier fileId, String key, JsonElement element) {
        float multiplier = element.getAsFloat();
        if (multiplier < 0.0F) {
            FarmLoader.LOGGER.warn("Biome growth file {} has a negative multiplier for {}, using 0.", fileId, key);
            return 0.0F;
        }
        return multiplier;
    }

    private record CacheKey(RegistryKey<World> world, RegistryKey<Biome> biome, Block block) {
    }
}
