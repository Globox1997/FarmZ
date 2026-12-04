package net.farmz.init;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.farmz.FarmMain;
import net.farmz.item.FarmersHatItem;
import net.farmz.item.WateringCan;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ChorusFruitItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import java.util.HashMap;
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
    public static final FoodProperties GOLDEN_BEETROOT_SOUP_FOOD = new FoodProperties.Builder().nutrition(12).saturationModifier(1.2F).usingConvertsTo(Items.BOWL).build();

    public static final Item FARMERS_HAT = register("farmers_hat", new FarmersHatItem(new Item.Properties().stacksTo(1)));

    public static final Item GLISTERING_GLOW_BERRIES = register("glistering_glow_berries", new ItemNameBlockItem(Blocks.CAVE_VINES, new Item.Properties().food(GLISTERING_GLOW_BERRIES_FOOD)));
    public static final Item BAKED_GOLDEN_POTATO = register("baked_golden_potato", new Item(new Item.Properties().food(BAKED_GOLDEN_POTATO_FOOD)));

    public static final Item GOLDEN_POTATO = register("golden_potato", new Item(new Item.Properties().food(GOLDEN_POTATO_FOOD)));
    public static final Item GOLDEN_BEETROOT = register("golden_beetroot", new Item(new Item.Properties().food(GOLDEN_BEETROOT_FOOD)));
    public static final Item GLISTERING_SWEET_BERRIES = register("glistering_sweet_berries", new Item(new Item.Properties().food(GLISTERING_SWEET_BERRIES_FOOD)));

    public static final Item GOLDEN_CHORUS_FRUIT = register("golden_chorus_fruit", new ChorusFruitItem(new Item.Properties().food(GOLDEN_CHORUS_FRUIT_FOOD)));
    public static final Item POPPED_GOLDEN_CHORUS_FRUIT = register("popped_golden_chorus_fruit", new Item(new Item.Properties()));

    public static final Item GOLDEN_BREAD = register("golden_bread", new Item(new Item.Properties().food(GOLDEN_BREAD_FOOD)));
    public static final Item GOLDEN_COOKIE = register("golden_cookie", new Item(new Item.Properties().food(GOLDEN_COOKIE_FOOD)));
    public static final Item GOLDEN_COCOA_BEANS = register("golden_cocoa_beans", new Item(new Item.Properties()));
    public static final Item GOLDEN_WHEAT = register("golden_wheat", new Item(new Item.Properties()));

    public static final Item GOLDEN_BEETROOT_SOUP = register("golden_beetroot_soup", new Item(new Item.Properties().stacksTo(1).food(GOLDEN_BEETROOT_SOUP_FOOD)));

    public static final Item COPPER_WATERING_CAN = register("copper_watering_can", new WateringCan(new Item.Properties().durability(3), 0));
    public static final Item GOLDEN_WATERING_CAN = register("golden_watering_can", new WateringCan(new Item.Properties().durability(5), 2));
    public static final Item IRON_WATERING_CAN = register("iron_watering_can", new WateringCan(new Item.Properties().durability(8), 1));
    public static final Item DIAMOND_WATERING_CAN = register("diamond_watering_can", new WateringCan(new Item.Properties().durability(12), 3));
    public static final Item NETHERITE_WATERING_CAN = register("netherite_watering_can", new WateringCan(new Item.Properties().durability(15).fireResistant(), 4));

    public static final Map<Block, Item> GOLDEN_CROP_ITEMS = new HashMap<>(Map.of(BlockInit.GOLDEN_POTATOES, ItemInit.GOLDEN_POTATO, BlockInit.GOLDEN_BEETROOTS, ItemInit.GOLDEN_BEETROOT,
            BlockInit.GOLDEN_CARROTS, Items.GOLDEN_CARROT, BlockInit.GLISTERING_SWEET_BERRY_BUSH, ItemInit.GLISTERING_SWEET_BERRIES, BlockInit.GLISTERING_CAVE_VINES, ItemInit.GLISTERING_GLOW_BERRIES,
            BlockInit.GLISTERING_CAVE_VINES_PLANT, ItemInit.GLISTERING_GLOW_BERRIES, BlockInit.GOLDEN_CHORUS_FLOWER, ItemInit.GOLDEN_CHORUS_FRUIT, BlockInit.GOLDEN_WHEAT, ItemInit.GOLDEN_WHEAT,
            BlockInit.GOLDEN_COCOA, ItemInit.GOLDEN_COCOA_BEANS));

    public static Item register(String id, Item item) {
        return register(FarmMain.identifierOf(id), item);
    }

    private static Item register(ResourceLocation id, Item item) {
        ItemGroupEvents.modifyEntriesEvent(FARMZ_ITEM_GROUP).register(entries -> entries.accept(item));
        return Registry.register(BuiltInRegistries.ITEM, id, item);
    }

    public static void init() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, FARMZ_ITEM_GROUP,
                FabricItemGroup.builder().icon(() -> new ItemStack(ItemInit.GOLDEN_BEETROOT)).title(Component.translatable("item.farmz.item_group")).build());
    }

}
