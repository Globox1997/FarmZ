package net.farmz.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.farmz.FarmMain;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashMap;
import java.util.Map;

public class FarmLoader implements SimpleSynchronousResourceReloadListener {

    public static final Logger LOGGER = LogManager.getLogger("FarmZ");

    public static final Map<ResourceLocation, Integer> GOLD_CHANCE_ITEMS = new HashMap<>();
    public static final Map<ResourceLocation, Integer> CLIENT_GOLD_CHANCE_ITEMS = new HashMap<>();

    @Override
    public ResourceLocation getFabricId() {
        return FarmMain.identifierOf("farm_loader");
    }

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        Map<ResourceLocation, Integer> goldChanceItems = new HashMap<>();

        resourceManager.listResourceStacks("farmer", id -> id.getPath().endsWith(".json")).forEach((id, resources) -> {
            Map<ResourceLocation, Integer> fileEntries = new HashMap<>();
            for (Resource resource : resources) {
                try (InputStream stream = resource.open()) {
                    JsonObject json = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();
                    if (json.has("replace") && json.get("replace").getAsBoolean()) {
                        fileEntries.clear();
                    }

                    for (String key : json.keySet()) {
                        if (key.equals("replace")) {
                            continue;
                        }
                        ResourceLocation itemId = ResourceLocation.parse(key);
                        if (!BuiltInRegistries.ITEM.containsKey(itemId)) {
                            LOGGER.warn("Item JSON references unknown item: {}, skipping.", key);
                            continue;
                        }
                        fileEntries.put(itemId, json.get(key).getAsInt());
                    }
                } catch (Exception e) {
                    LOGGER.error("Failed to load item file {} from {}: {}", id, resource.sourcePackId(), e.toString());
                }
            }
            goldChanceItems.putAll(fileEntries);
        });

        GOLD_CHANCE_ITEMS.clear();
        GOLD_CHANCE_ITEMS.putAll(goldChanceItems);
    }
}
