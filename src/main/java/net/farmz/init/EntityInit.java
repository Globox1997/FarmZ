package net.farmz.init;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.farmz.FarmMain;
import net.farmz.entity.BeethuutEntity;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

public class EntityInit {

    public static final EntityType<BeethuutEntity> BEETHUUT = register("beethuut", true,
            EntityType.Builder.of(BeethuutEntity::new, MobCategory.CREATURE).sized(0.7F, 1.0F).eyeHeight(0.6F));


    private static <T extends Entity> EntityType<T> register(String id, boolean spawnEgg, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FarmMain.identifierOf(id));
        EntityType<T> entityType = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
        if (spawnEgg) {
            ItemInit.register("spawn_" + id, SpawnEggItem::new, new Item.Properties().spawnEgg(entityType));
        }
        return entityType;
    }

    public static void init() {
        FabricDefaultAttributeRegistry.register(BEETHUUT, BeethuutEntity.createBeethuutAttributes());
    }
}
