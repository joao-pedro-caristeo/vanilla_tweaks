package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.armortrim.ArmorTrim;
import net.minecraft.network.chat.Component;
import com.vanillatweaks.legacy.Events.ItemTooltipEvent;

public final class TrimTooltipHandler {
    public static void tooltip(ItemTooltipEvent event) {
        if(event.getEntity()==null)return;
        var trim=ArmorTrim.getTrim(event.getEntity().level().registryAccess(),event.getItemStack()).orElse(null);
        if (trim == null) return;
        trim.pattern().unwrapKey().ifPresent(key -> {
            String id = key.location().getPath();
            event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.pattern." + id).withStyle(ChatFormatting.GRAY));
            if (Screen.hasShiftDown()) event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.pattern." + id + ".detail").withStyle(ChatFormatting.DARK_GRAY));
        });
        trim.material().unwrapKey().ifPresent(key -> {
            String id = key.location().getPath();
            event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.material." + id).withStyle(ChatFormatting.GRAY));
            if (Screen.hasShiftDown()) event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.material." + id + ".detail").withStyle(ChatFormatting.DARK_GRAY));
        });
        if (!Screen.hasShiftDown()) event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
    }
    private TrimTooltipHandler() {}
}
