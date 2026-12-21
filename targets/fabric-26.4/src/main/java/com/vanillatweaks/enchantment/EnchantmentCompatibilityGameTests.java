package com.vanillatweaks.enchantment;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.toolmode.ModDataComponents;
import com.vanillatweaks.toolmode.ToolMode;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(VanillaTweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EnchantmentCompatibilityGameTests {
    @GameTest(template = "spawner_tweaks")
    public static void logicalWhitelistAndMergeGroups(GameTestHelper helper) {
        var registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> sharpness = registry.getOrThrow(Enchantments.SHARPNESS);
        Holder<Enchantment> smite = registry.getOrThrow(Enchantments.SMITE);
        Holder<Enchantment> fire = registry.getOrThrow(Enchantments.FIRE_ASPECT);
        Holder<Enchantment> fortune = registry.getOrThrow(Enchantments.FORTUNE);
        Holder<Enchantment> silk = registry.getOrThrow(Enchantments.SILK_TOUCH);
        Holder<Enchantment> protection = registry.getOrThrow(Enchantments.PROTECTION);

        valid(helper, Items.DIAMOND_SWORD.getDefaultInstance(), sharpness, true, "Sharpness on sword");
        valid(helper, Items.DIAMOND_AXE.getDefaultInstance(), sharpness, true, "Sharpness on axe");
        valid(helper, Items.SHIELD.getDefaultInstance(), sharpness, false, "Sharpness on shield");
        valid(helper, Items.SHIELD.getDefaultInstance(), fire, false, "Fire Aspect on shield");
        valid(helper, Items.DIAMOND_CHESTPLATE.getDefaultInstance(), sharpness, false, "Sharpness on armor");
        valid(helper, Items.ELYTRA.getDefaultInstance(), sharpness, false, "Sharpness on Elytra");
        valid(helper, Items.DIAMOND_PICKAXE.getDefaultInstance(), sharpness, false, "Sharpness on pickaxe");
        valid(helper, Items.DIAMOND_SHOVEL.getDefaultInstance(), sharpness, false, "Sharpness on shovel");
        valid(helper, Items.DIAMOND_HOE.getDefaultInstance(), sharpness, false, "Sharpness on hoe");
        valid(helper, Items.DIAMOND_SWORD.getDefaultInstance(), fortune, false, "Fortune on sword");
        valid(helper, Items.BOW.getDefaultInstance(), protection, false, "Protection on bow");
        valid(helper, Items.DIAMOND_HORSE_ARMOR.getDefaultInstance(), protection, true, "Protection on horse armor");
        valid(helper, Items.DIAMOND_HORSE_ARMOR.getDefaultInstance(), registry.getOrThrow(Enchantments.FEATHER_FALLING), true,
                "Feather Falling on horse armor");
        valid(helper, Items.DIAMOND_HORSE_ARMOR.getDefaultInstance(), registry.getOrThrow(Enchantments.FROST_WALKER), true,
                "Frost Walker on horse armor");
        valid(helper, Items.CROSSBOW.getDefaultInstance(), registry.getOrThrow(Enchantments.INFINITY), true,
                "Infinity on crossbow");
        valid(helper, Items.DIAMOND_PICKAXE.getDefaultInstance(), fortune, true, "Fortune on pickaxe");
        valid(helper, Items.DIAMOND_PICKAXE.getDefaultInstance(), silk, true, "Silk Touch on pickaxe");
        helper.assertTrue(EnchantmentCompatibilityRegistry.compatible(sharpness, smite),
                "Sharpness and Smite should be merge-compatible");
        helper.assertTrue(EnchantmentCompatibilityRegistry.compatible(fortune, silk),
                "Fortune and Silk Touch should be merge-compatible");

        ItemStack toggled = Items.DIAMOND_PICKAXE.getDefaultInstance();
        toggled.enchant(fortune, 3);
        toggled.enchant(silk, 1);
        toggled.set(ModDataComponents.TOOL_MODE.get(), ToolMode.FORTUNE);
        ItemStack copied = toggled.copy();
        helper.assertTrue(copied.getOrDefault(ModDataComponents.TOOL_MODE.get(), ToolMode.SILK_TOUCH) == ToolMode.FORTUNE,
                "Tool mode did not persist through an ItemStack data-component copy");
        helper.assertTrue(copied.getEnchantmentLevel(fortune) == 3 && copied.getEnchantmentLevel(silk) == 1,
                "Toggle persistence changed stored enchantment levels");
        helper.succeed();
    }

    private static void valid(GameTestHelper helper, ItemStack stack, Holder<Enchantment> enchantment,
                              boolean expected, String description) {
        helper.assertTrue(EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, enchantment) == expected,
                description + " returned the wrong compatibility result");
    }

    private EnchantmentCompatibilityGameTests() {}
}
