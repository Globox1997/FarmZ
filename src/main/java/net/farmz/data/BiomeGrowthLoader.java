package net.farmz.data;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.farmz.FarmMain;
import net.farmz.init.ConfigInit;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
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
    private static final Map<ResourceKey<Biome>, Float> DOWNFALL_CACHE = new HashMap<>();
    private static final Map<Block, Boolean> LISTED_CACHE = new HashMap<>();

    @Override
    public ResourceLocation getFabricId() {
        return FarmMain.identifierOf("biome_growth_loader");
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        List<BiomeGrowthModifier> biomeGrowthModifiers = new ArrayList<>();

        resourceManager.listResourceStacks("biome_growth", id -> id.getPath().endsWith(".json")).forEach((id, resources) -> {
            List<BiomeGrowthModifier> fileModifiers = new ArrayList<>();
            for (Resource resource : resources) {
                try (InputStream stream = resource.open()) {
                    JsonObject json = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();
                    if (json.has("replace") && json.get("replace").getAsBoolean()) {
                        fileModifiers.clear();
                    }
                    fileModifiers.add(parseModifier(id, json));
                } catch (Exception e) {
                    FarmLoader.LOGGER.error("Failed to load biome growth file {} from {}: {}", id, resource.sourcePackId(), e.toString());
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

    public static float getRandomTickMultiplier(ServerLevel world, BlockPos pos, BlockState state) {
        if (!ConfigInit.CONFIG.biomeGrowthAffectsRandomTickCrops || BIOME_GROWTH_MODIFIERS.isEmpty()) {
            return 1.0F;
        }
        if (state.getBlock() instanceof CropBlock cropBlock) {
            if (cropBlock.isMaxAge(state)) {
                return 1.0F;
            }
        } else if (!LISTED_CACHE.computeIfAbsent(state.getBlock(), block -> BIOME_GROWTH_MODIFIERS.stream().anyMatch(modifier -> modifier.listsCrop(state)))) {
            return 1.0F;
        }
        return getGrowthMultiplier(world, pos, state);
    }

    public static float getGrowthMultiplier(ServerLevel world, BlockPos pos, BlockState state) {
        if (BIOME_GROWTH_MODIFIERS.isEmpty()) {
            return 1.0F;
        }
        Holder<Biome> biome = world.getBiome(pos);
        if (biome.unwrapKey().isEmpty()) {
            return computeGrowthMultiplier(world, biome, state);
        }
        return MULTIPLIER_CACHE.computeIfAbsent(new CacheKey(world.dimension(), biome.unwrapKey().get(), state.getBlock()), key -> computeGrowthMultiplier(world, biome, state));
    }

    private static float computeGrowthMultiplier(ServerLevel world, Holder<Biome> biome, BlockState state) {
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
            if (modifier.matches(world.dimension().location(), biome, downfall)) {
                multiplier *= modifier.getMultiplier(state);
            }
        }
        return multiplier;
    }

    private static float getDownfall(ServerLevel world, Holder<Biome> biome) {
        if (biome.unwrapKey().isPresent() && DOWNFALL_CACHE.containsKey(biome.unwrapKey().get())) {
            return DOWNFALL_CACHE.get(biome.unwrapKey().get());
        }
        float downfall = Biome.NETWORK_CODEC.encodeStart(world.registryAccess().createSerializationContext(JsonOps.INSTANCE), biome.value()).result()
                .filter(JsonElement::isJsonObject).map(json -> json.getAsJsonObject().get("downfall")).map(JsonElement::getAsFloat).orElse(Float.NaN);
        biome.unwrapKey().ifPresent(key -> DOWNFALL_CACHE.put(key, downfall));
        return downfall;
    }

    private static BiomeGrowthModifier parseModifier(ResourceLocation fileId, JsonObject json) {
        Set<ResourceLocation> biomes = new HashSet<>();
        List<TagKey<Biome>> biomeTags = new ArrayList<>();
        if (json.has("biomes")) {
            for (JsonElement element : json.getAsJsonArray("biomes")) {
                String biome = element.getAsString();
                if (biome.startsWith("#")) {
                    biomeTags.add(TagKey.create(Registries.BIOME, ResourceLocation.parse(biome.substring(1))));
                } else {
                    biomes.add(ResourceLocation.parse(biome));
                }
            }
        }

        Set<ResourceLocation> dimensions = new HashSet<>();
        if (json.has("dimensions")) {
            for (JsonElement element : json.getAsJsonArray("dimensions")) {
                dimensions.add(ResourceLocation.parse(element.getAsString()));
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
                    cropTags.put(TagKey.create(Registries.BLOCK, ResourceLocation.parse(key.substring(1))), cropMultiplier);
                } else if (BuiltInRegistries.BLOCK.containsKey(ResourceLocation.parse(key))) {
                    crops.put(BuiltInRegistries.BLOCK.get(ResourceLocation.parse(key)), cropMultiplier);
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

    private static float parseMultiplier(ResourceLocation fileId, String key, JsonElement element) {
        float multiplier = element.getAsFloat();
        if (multiplier < 0.0F) {
            FarmLoader.LOGGER.warn("Biome growth file {} has a negative multiplier for {}, using 0.", fileId, key);
            return 0.0F;
        }
        return multiplier;
    }

    private record CacheKey(ResourceKey<Level> world, ResourceKey<Biome> biome, Block block) {
    }
}
