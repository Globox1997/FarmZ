package net.farmz.init;

import net.farmz.FarmMain;
import net.farmz.item.FarmersHatItem;
import net.farmz.item.WateringCan;
import net.farmz.platform.Services;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.Map;

public class ItemInit {

    // Item Group
    public static final ResourceKey<CreativeModeTab> FARMZ_ITEM_GROUP = ResourceKey.create(Registries.CREATIVE_MODE_TAB, FarmMain.identifierOf("item_group"));

    public static final FoodProperties GLISTERING_SWEET_BERRIES_FOOD = new FoodProperties.Builder().nutrition(4).saturationModifier(0.2F).build();
    public static final FoodProperties GLISTERING_GLOW_BERRIES_FOOD = new FoodProperties.Builder().nutrition(4).saturationModifier(0.2F).build();
    public static final FoodProperties GOLDEN_POTATO_FOOD = new FoodProperties.Builder().nutrition(2).saturationModifier(0.6F).build();
    public static final FoodProperties BAKED_GOLDEN_POTATO_FOOD = new FoodProperties.Builder().nutrition(10).saturationModifier(1.2F).build();
    public static final FoodProperties GOLDEN_BEETROOT_FOOD = new FoodProperties.Builder().nutrition(2).saturationModifier(1.2F).build();
    public static final FoodProperties GOLDEN_CHORUS_FRUIT_FOOD = new FoodProperties.Builder().nutrition(8).saturationModifier(0.6F).alwaysEdible().build();
    public static final FoodProperties GOLDEN_BREAD_FOOD = new FoodProperties.Builder().nutrition(10).saturationModifier(1.2F).alwaysEdible().build();
    public static final FoodProperties GOLDEN_COOKIE_FOOD = new FoodProperties.Builder().nutrition(4).saturationModifier(0.2F).alwaysEdible().build();
    public static final FoodProperties GOLDEN_BEETROOT_SOUP_FOOD = new FoodProperties.Builder().nutrition(12).saturationModifier(1.2F).build();

    public static Item FARMERS_HAT;
    public static Item GLISTERING_GLOW_BERRIES;
    public static Item BAKED_GOLDEN_POTATO;
    public static Item GOLDEN_POTATO;
    public static Item GOLDEN_BEETROOT;
    public static Item GLISTERING_SWEET_BERRIES;
    public static Item GOLDEN_CHORUS_FRUIT;
    public static Item POPPED_GOLDEN_CHORUS_FRUIT;
    public static Item GOLDEN_BREAD;
    public static Item GOLDEN_COOKIE;
    public static Item GOLDEN_COCOA_BEANS;
    public static Item GOLDEN_WHEAT;
    public static Item GOLDEN_BEETROOT_SOUP;
    public static Item COPPER_WATERING_CAN;
    public static Item GOLDEN_WATERING_CAN;
    public static Item IRON_WATERING_CAN;
    public static Item DIAMOND_WATERING_CAN;
    public static Item NETHERITE_WATERING_CAN;

    public static Item BEETHUUT_EGG;
    public static Item SPRINKLER;
    public static Item SPAWN_BEETHUUT;

    public static final Map<Block, Item> GOLDEN_CROP_ITEMS = new HashMap<>();

    private static final List<Item> ITEM_GROUP_ITEMS = new ArrayList<>();

    public static void register(BiConsumer<Identifier, Item> registrar) {
        FARMERS_HAT = create(registrar, "farmers_hat", FarmersHatItem::new, new Item.Properties().stacksTo(1).equippable(EquipmentSlot.HEAD));
        GLISTERING_GLOW_BERRIES = create(registrar, "glistering_glow_berries", settings -> new BlockItem(Blocks.CAVE_VINES, settings.useItemDescriptionPrefix()), new Item.Properties().food(GLISTERING_GLOW_BERRIES_FOOD));
        BAKED_GOLDEN_POTATO = create(registrar, "baked_golden_potato", Item::new, new Item.Properties().food(BAKED_GOLDEN_POTATO_FOOD));
        GOLDEN_POTATO = create(registrar, "golden_potato", Item::new, new Item.Properties().food(GOLDEN_POTATO_FOOD));
        GOLDEN_BEETROOT = create(registrar, "golden_beetroot", Item::new, new Item.Properties().food(GOLDEN_BEETROOT_FOOD));
        GLISTERING_SWEET_BERRIES = create(registrar, "glistering_sweet_berries", Item::new, new Item.Properties().food(GLISTERING_SWEET_BERRIES_FOOD));
        GOLDEN_CHORUS_FRUIT = create(registrar, "golden_chorus_fruit", Item::new, new Item.Properties().food(GOLDEN_CHORUS_FRUIT_FOOD, Consumables.CHORUS_FRUIT).useCooldown(1.0F));
        POPPED_GOLDEN_CHORUS_FRUIT = create(registrar, "popped_golden_chorus_fruit", Item::new, new Item.Properties());
        GOLDEN_BREAD = create(registrar, "golden_bread", Item::new, new Item.Properties().food(GOLDEN_BREAD_FOOD));
        GOLDEN_COOKIE = create(registrar, "golden_cookie", Item::new, new Item.Properties().food(GOLDEN_COOKIE_FOOD));
        GOLDEN_COCOA_BEANS = create(registrar, "golden_cocoa_beans", Item::new, new Item.Properties());
        GOLDEN_WHEAT = create(registrar, "golden_wheat", Item::new, new Item.Properties());
        GOLDEN_BEETROOT_SOUP = create(registrar, "golden_beetroot_soup", Item::new, new Item.Properties().stacksTo(1).food(GOLDEN_BEETROOT_SOUP_FOOD).usingConvertsTo(Items.BOWL));
        COPPER_WATERING_CAN = create(registrar, "copper_watering_can", settings -> new WateringCan(settings, 0), new Item.Properties().durability(3));
        GOLDEN_WATERING_CAN = create(registrar, "golden_watering_can", settings -> new WateringCan(settings, 2), new Item.Properties().durability(5));
        IRON_WATERING_CAN = create(registrar, "iron_watering_can", settings -> new WateringCan(settings, 1), new Item.Properties().durability(8));
        DIAMOND_WATERING_CAN = create(registrar, "diamond_watering_can", settings -> new WateringCan(settings, 3), new Item.Properties().durability(12));
        NETHERITE_WATERING_CAN = create(registrar, "netherite_watering_can", settings -> new WateringCan(settings, 4), new Item.Properties().durability(15).fireResistant());
        Item.BY_BLOCK.put(Blocks.CAVE_VINES, Items.GLOW_BERRIES);

        BEETHUUT_EGG = createBlockItem(registrar, BlockInit.BEETHUUT_EGG);
        SPRINKLER = createBlockItem(registrar, BlockInit.SPRINKLER);

        SPAWN_BEETHUUT = create(registrar, "spawn_beethuut", SpawnEggItem::new, new Item.Properties().spawnEgg(EntityInit.BEETHUUT));

        GOLDEN_CROP_ITEMS.putAll(Map.of(BlockInit.GOLDEN_POTATOES, ItemInit.GOLDEN_POTATO, BlockInit.GOLDEN_BEETROOTS, ItemInit.GOLDEN_BEETROOT,
                BlockInit.GOLDEN_CARROTS, Items.GOLDEN_CARROT, BlockInit.GLISTERING_SWEET_BERRY_BUSH, ItemInit.GLISTERING_SWEET_BERRIES, BlockInit.GLISTERING_CAVE_VINES, ItemInit.GLISTERING_GLOW_BERRIES,
                BlockInit.GLISTERING_CAVE_VINES_PLANT, ItemInit.GLISTERING_GLOW_BERRIES, BlockInit.GOLDEN_CHORUS_FLOWER, ItemInit.GOLDEN_CHORUS_FRUIT, BlockInit.GOLDEN_WHEAT, ItemInit.GOLDEN_WHEAT,
                BlockInit.GOLDEN_COCOA, ItemInit.GOLDEN_COCOA_BEANS));
    }

    private static Item create(BiConsumer<Identifier, Item> registrar, String id, Function<Item.Properties, Item> factory, Item.Properties settings) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, FarmMain.identifierOf(id));
        Item item = factory.apply(settings.setId(key));
        registrar.accept(key.identifier(), item);
        ITEM_GROUP_ITEMS.add(item);
        return item;
    }

    private static Item createBlockItem(BiConsumer<Identifier, Item> registrar, Block block) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, block.builtInRegistryHolder().key().identifier());
        BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(key));
        blockItem.registerBlocks(Item.BY_BLOCK, blockItem);
        registrar.accept(key.identifier(), blockItem);
        ITEM_GROUP_ITEMS.add(blockItem);
        return blockItem;
    }

    public static void registerCreativeModeTab(BiConsumer<Identifier, CreativeModeTab> registrar) {
        registrar.accept(FARMZ_ITEM_GROUP.identifier(), Services.PLATFORM.createCreativeModeTab(Component.translatable("item.farmz.item_group"), () -> new ItemStack(ItemInit.GOLDEN_BEETROOT), ITEM_GROUP_ITEMS));
    }

}
