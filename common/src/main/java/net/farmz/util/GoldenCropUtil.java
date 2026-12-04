package net.farmz.util;

import net.farmz.FarmMain;
import net.farmz.block.SprinklerBlock;
import net.farmz.data.FarmLoader;
import net.farmz.init.ConfigInit;
import net.levelz.access.LevelManagerAccess;
import net.levelz.entity.LevelExperienceOrbEntity;
import net.levelz.level.LevelManager;
import net.levelz.level.PlayerSkill;
import net.levelz.level.SkillBonus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class GoldenCropUtil {

    public static void setGoldenBlockState(Level world, BlockPos pos, BlockState state, LivingEntity placer) {
        if (!world.isClientSide() && placer != null) {
            int goldenPlantChance = 0;
            if (FarmMain.isLevelzLoaded && placer instanceof Player playerEntity) {
                goldenPlantChance += levelZGoldenPlantChanceBonus(playerEntity);
            }
            for (EquipmentSlot slot : EquipmentSlot.VALUES) {
                if (slot.getType() != EquipmentSlot.Type.HAND && slot.getType() != EquipmentSlot.Type.HUMANOID_ARMOR) {
                    continue;
                }
                ItemStack stack = placer.getItemBySlot(slot);
                Identifier itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (FarmLoader.GOLD_CHANCE_ITEMS.containsKey(itemId)) {
                    goldenPlantChance += FarmLoader.GOLD_CHANCE_ITEMS.get(itemId);
                }
            }
            if (state.hasProperty(SprinklerBlock.GOLDEN) && goldenPlantChance > 0 && world.getRandom().nextInt(100) < goldenPlantChance) {
                world.setBlockAndUpdate(pos, state.setValue(SprinklerBlock.GOLDEN, true));
            }
        }
    }

    public static void dropGoldenPlantExperience(BlockState state, ServerLevel world, BlockPos pos, ItemStack tool, boolean dropExperience) {
        if (dropExperience) {
            int i = EnchantmentHelper.processBlockExperience(world, tool, UniformInt.of(ConfigInit.CONFIG.goldenPlantMinXp, ConfigInit.CONFIG.goldenPlantMaxXp).sample(world.getRandom()));
            if (i > 0 && world.getGameRules().get(GameRules.BLOCK_DROPS)) {
                ExperienceOrb.award(world, Vec3.atCenterOf(pos), i);

                if (FarmMain.isLevelzLoaded) {
                    LevelExperienceOrbEntity.spawn(world, Vec3.atCenterOf(pos), (int) (i * ConfigInit.CONFIG.goldenPlantXPMultiplier));
                }
            }
        }
    }

    private static int levelZGoldenPlantChanceBonus(Player playerEntity) {
        if (EnchantmentHelper.getEnchantmentLevel(playerEntity.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH), playerEntity) <= 0) {
            if (LevelManager.BONUSES.containsKey("plantDropChance")) {
                LevelManager levelManager = ((LevelManagerAccess) playerEntity).getLevelManager();
                SkillBonus skillBonus = LevelManager.BONUSES.get("plantDropChance");
                PlayerSkill playerSkill = levelManager.getPlayerSkills().get(skillBonus.getId());
                if (playerSkill != null) {
                    return (int) (playerSkill.getLevel() * net.levelz.init.ConfigInit.CONFIG.plantDropChanceBonus * 100);
                }
            }
        }
        return 0;
    }
}
