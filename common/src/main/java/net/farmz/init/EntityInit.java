package net.farmz.init;

import net.farmz.FarmMain;
import net.farmz.entity.BeethuutEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

import java.util.function.BiConsumer;

public class EntityInit {

    public static EntityType<BeethuutEntity> BEETHUUT;

    public static void register(BiConsumer<Identifier, EntityType<?>> registrar) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, FarmMain.identifierOf("beethuut"));
        BEETHUUT = EntityType.Builder.of(BeethuutEntity::new, MobCategory.CREATURE).sized(0.7F, 1.0F).eyeHeight(0.6F).build(key);
        registrar.accept(key.identifier(), BEETHUUT);
    }

    public static void registerAttributes(BiConsumer<EntityType<? extends LivingEntity>, AttributeSupplier> registrar) {
        registrar.accept(BEETHUUT, BeethuutEntity.createBeethuutAttributes().build());
    }
}
