package net.farmz.init;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.farmz.FarmMain;
import net.farmz.item.FarmersHatItem;
import net.farmz.item.WateringCan;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import java.util.HashMap;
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

    public static final Item FARMERS_HAT = register("farmers_hat", FarmersHatItem::new, new Item.Properties().stacksTo(1).equippable(EquipmentSlot.HEAD));

    public static final Item GLISTERING_GLOW_BERRIES = register("glistering_glow_berries", settings -> new BlockItem(Blocks.CAVE_VINES, settings.useItemDescriptionPrefix()), new Item.Properties().food(GLISTERING_GLOW_BERRIES_FOOD));
    public static final Item BAKED_GOLDEN_POTATO = register("baked_golden_potato", Item::new, new Item.Properties().food(BAKED_GOLDEN_POTATO_FOOD));

    public static final Item GOLDEN_POTATO = register("golden_potato", Item::new, new Item.Properties().food(GOLDEN_POTATO_FOOD));
    public static final Item GOLDEN_BEETROOT = register("golden_beetroot", Item::new, new Item.Properties().food(GOLDEN_BEETROOT_FOOD));
    public static final Item GLISTERING_SWEET_BERRIES = register("glistering_sweet_berries", Item::new, new Item.Properties().food(GLISTERING_SWEET_BERRIES_FOOD));

    public static final Item GOLDEN_CHORUS_FRUIT = register("golden_chorus_fruit", Item::new, new Item.Properties().food(GOLDEN_CHORUS_FRUIT_FOOD, Consumables.CHORUS_FRUIT).useCooldown(1.0F));
    public static final Item POPPED_GOLDEN_CHORUS_FRUIT = register("popped_golden_chorus_fruit", Item::new, new Item.Properties());

    public static final Item GOLDEN_BREAD = register("golden_bread", Item::new, new Item.Properties().food(GOLDEN_BREAD_FOOD));
    public static final Item GOLDEN_COOKIE = register("golden_cookie", Item::new, new Item.Properties().food(GOLDEN_COOKIE_FOOD));
    public static final Item GOLDEN_COCOA_BEANS = register("golden_cocoa_beans", Item::new, new Item.Properties());
    public static final Item GOLDEN_WHEAT = register("golden_wheat", Item::new, new Item.Properties());

    public static final Item GOLDEN_BEETROOT_SOUP = register("golden_beetroot_soup", Item::new, new Item.Properties().stacksTo(1).food(GOLDEN_BEETROOT_SOUP_FOOD).usingConvertsTo(Items.BOWL));

    public static final Item COPPER_WATERING_CAN = register("copper_watering_can", settings -> new WateringCan(settings, 0), new Item.Properties().durability(3));
    public static final Item GOLDEN_WATERING_CAN = register("golden_watering_can", settings -> new WateringCan(settings, 2), new Item.Properties().durability(5));
    public static final Item IRON_WATERING_CAN = register("iron_watering_can", settings -> new WateringCan(settings, 1), new Item.Properties().durability(8));
    public static final Item DIAMOND_WATERING_CAN = register("diamond_watering_can", settings -> new WateringCan(settings, 3), new Item.Properties().durability(12));
    public static final Item NETHERITE_WATERING_CAN = register("netherite_watering_can", settings -> new WateringCan(settings, 4), new Item.Properties().durability(15).fireResistant());

    public static final Map<Block, Item> GOLDEN_CROP_ITEMS = new HashMap<>(Map.of(BlockInit.GOLDEN_POTATOES, ItemInit.GOLDEN_POTATO, BlockInit.GOLDEN_BEETROOTS, ItemInit.GOLDEN_BEETROOT,
            BlockInit.GOLDEN_CARROTS, Items.GOLDEN_CARROT, BlockInit.GLISTERING_SWEET_BERRY_BUSH, ItemInit.GLISTERING_SWEET_BERRIES, BlockInit.GLISTERING_CAVE_VINES, ItemInit.GLISTERING_GLOW_BERRIES,
            BlockInit.GLISTERING_CAVE_VINES_PLANT, ItemInit.GLISTERING_GLOW_BERRIES, BlockInit.GOLDEN_CHORUS_FLOWER, ItemInit.GOLDEN_CHORUS_FRUIT, BlockInit.GOLDEN_WHEAT, ItemInit.GOLDEN_WHEAT,
            BlockInit.GOLDEN_COCOA, ItemInit.GOLDEN_COCOA_BEANS));

    public static Item register(String id, Function<Item.Properties, Item> factory, Item.Properties settings) {
        return register(ResourceKey.create(Registries.ITEM, FarmMain.identifierOf(id)), factory, settings);
    }

    private static Item register(ResourceKey<Item> key, Function<Item.Properties, Item> factory, Item.Properties settings) {
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(settings.setId(key)));
        CreativeModeTabEvents.modifyOutputEvent(FARMZ_ITEM_GROUP).register(entries -> entries.accept(item));
        return item;
    }

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FARMZ_ITEM_GROUP,
                FabricCreativeModeTab.builder().icon(() -> new ItemStack(ItemInit.GOLDEN_BEETROOT)).title(Component.translatable("item.farmz.item_group")).build());
    }

}
