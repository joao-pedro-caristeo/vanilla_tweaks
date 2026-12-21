package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID, value = Dist.CLIENT)
public final class TrimTooltipHandler {
    @SubscribeEvent
    public static void tooltip(ItemTooltipEvent event) {
        var trim = event.getItemStack().get(DataComponents.TRIM);
        if (trim == null) return;
        trim.pattern().unwrapKey().ifPresent(key -> {
            String id = key.identifier().getPath();
            event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.pattern." + id).withStyle(ChatFormatting.GRAY));
            if (net.minecraft.client.Minecraft.getInstance().hasShiftDown()) event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.pattern." + id + ".detail").withStyle(ChatFormatting.DARK_GRAY));
        });
        trim.material().unwrapKey().ifPresent(key -> {
            String id = key.identifier().getPath();
            event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.material." + id).withStyle(ChatFormatting.GRAY));
            if (net.minecraft.client.Minecraft.getInstance().hasShiftDown()) event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.material." + id + ".detail").withStyle(ChatFormatting.DARK_GRAY));
        });
        if (!net.minecraft.client.Minecraft.getInstance().hasShiftDown()) event.getToolTip().add(Component.translatable("tooltip.vanillatweaks.hold_shift").withStyle(ChatFormatting.DARK_GRAY));
    }
    private TrimTooltipHandler() {}
}
