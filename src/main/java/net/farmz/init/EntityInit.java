package net.farmz.init;

import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.farmz.FarmMain;
import net.farmz.entity.BeethuutEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public class EntityInit {

    public static final EntityType<BeethuutEntity> BEETHUUT = register("beethuut", 10757932, 2846762,
            EntityType.Builder.of(BeethuutEntity::new, MobCategory.CREATURE).sized(0.7F, 1.0F).eyeHeight(0.6F).build());


    private static <T extends Entity> EntityType<T> register(String id, int primaryColor, int secondaryColor, EntityType<T> entityType) {
        if (primaryColor != 0) {
            Item item = Registry.register(BuiltInRegistries.ITEM, FarmMain.identifierOf("spawn_" + id),
                    new SpawnEggItem((EntityType<? extends Mob>) entityType, primaryColor, secondaryColor, new Item.Properties()));
            ItemGroupEvents.modifyEntriesEvent(ItemInit.FARMZ_ITEM_GROUP).register(entries -> entries.accept(item));
        }
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, FarmMain.identifierOf(id), entityType);
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(BEETHUUT, BeethuutEntity.createBeethuutAttributes());
    }
}
