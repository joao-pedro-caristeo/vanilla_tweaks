package com.vanillatweaks.toolmode;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

import com.vanillatweaks.legacy.Events.ItemTooltipEvent;

public final class ToolModeTooltipHandler {
    public static void tooltip(ItemTooltipEvent event){
        var player=event.getEntity(); if(player==null)return;

        var stack=event.getItemStack();
        if (!stack.is(Items.ENCHANTED_BOOK)) {
            var stored = EnchantmentHelper.getEnchantments(stack);
            for (var entry : stored.entrySet()) {
                if (!EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, entry.getKey())) {
                    event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.inactive_invalid_enchantment",
                            entry.getKey().getFullname(entry.getValue())).withStyle(ChatFormatting.RED));
                }
            }
        }
        int silk=EnchantmentHelper.getItemEnchantmentLevel(Enchantments.SILK_TOUCH,stack);
        int fortune=EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLOCK_FORTUNE,stack);
        if(silk==0||fortune==0)return;
        ToolMode mode=ToolModeHandler.mode(stack);
        event.getToolTip().add(Component.translatable(mode==ToolMode.SILK_TOUCH?"tooltip.vanillatweaks.active_mode.silk":"tooltip.vanillatweaks.active_mode.fortune",fortune).withStyle(ChatFormatting.AQUA));
        if(Screen.hasShiftDown())event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.tool_mode_toggle").withStyle(ChatFormatting.DARK_GRAY));
    }
    private ToolModeTooltipHandler(){}
}
