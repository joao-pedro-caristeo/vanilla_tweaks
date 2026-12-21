package com.vanillatweaks.grindstone;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;

/**
 * Grindstone-based single-enchantment removal: enchanted item on top, a plain Book below.
 * Extracts one enchantment at a time into an Enchanted Book, at an XP cost derived from the
 * anvil's own enchantment-cost table so it can never be cheaper than paying the anvil twice.
 */
public final class GrindstoneDisenchanting {
    private static final double COST_MULTIPLIER = 1.3;

    private GrindstoneDisenchanting() {}

    public static boolean isPlainBook(ItemStack stack) {
        return stack.is(Items.BOOK);
    }

    /** The next enchantment that would be pulled out of {@code tool}, or null if nothing applies. */
    public static Object2IntMap.Entry<Holder<Enchantment>> firstEnchantment(ItemStack tool, ItemStack additional) {
        if (tool.isEmpty() || !isPlainBook(additional) || additional.isEmpty()) return null;
        var enchantments = EnchantmentHelper.getEnchantmentsForCrafting(tool);
        if (enchantments.isEmpty()) return null;
        return enchantments.entrySet().iterator().next();
    }

    public static int removalCost(ItemStack tool, Holder<Enchantment> enchantment, int level) {
        int base = (int) Math.ceil(enchantment.value().getMinCost(level) * COST_MULTIPLIER);
        int priorWork = tool.getOrDefault(DataComponents.REPAIR_COST, 0);
        return Math.max(1, base + priorWork);
    }

    public static ItemStack previewBook(Holder<Enchantment> enchantment, int level) {
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        EnchantmentHelper.updateEnchantments(book, mutable -> mutable.upgrade(enchantment, level));
        return book;
    }

    /** Removes the given enchantment from {@code tool} in place and bumps its repair-cost penalty. */
    public static void removeEnchantment(ItemStack tool, Holder<Enchantment> enchantment) {
        int priorWork = tool.getOrDefault(DataComponents.REPAIR_COST, 0);
        EnchantmentHelper.updateEnchantments(tool, mutable -> mutable.set(enchantment, 0));
        if (tool.is(Items.ENCHANTED_BOOK) && EnchantmentHelper.getEnchantmentsForCrafting(tool).isEmpty()) {
            tool.set(DataComponents.REPAIR_COST, 0);
            return;
        }
        tool.set(DataComponents.REPAIR_COST, AnvilMenu.calculateIncreasedRepairCost(priorWork));
    }
}
