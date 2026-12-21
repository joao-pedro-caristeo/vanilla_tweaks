package com.vanillatweaks.mixin.client;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Hud.class)
abstract class GuiDurabilityWarningMixin {
    @Redirect(method = "extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getHighlightTip(Lnet/minecraft/network/chat/Component;)Lnet/minecraft/network/chat/Component;"))
    private Component vanillatweaks$lowDurabilityMessage(ItemStack stack, Component vanillaName) {
        if (!ServerConfig.DURABILITY_WARNING.get() || !isLowDurability(stack)) return stack.getHighlightTip(vanillaName);
        return Component.translatable("hud.vanillatweaks.low_durability", simpleType(stack)).withStyle(ChatFormatting.RED);
    }

    private static boolean isLowDurability(ItemStack stack) {
        if (!stack.isDamageableItem() || stack.getMaxDamage() <= 0) return false;
        int remaining = stack.getMaxDamage() - stack.getDamageValue();
        return (double) remaining / stack.getMaxDamage() <= ServerConfig.DURABILITY_WARNING_THRESHOLD.get();
    }

    private static Component simpleType(ItemStack stack) {
        if (stack.is(ItemTags.PICKAXES)) return type("pickaxe");
        if (stack.is(ItemTags.AXES)) return type("axe");
        if (stack.is(ItemTags.SHOVELS)) return type("shovel");
        if (stack.is(ItemTags.HOES)) return type("hoe");
        if (stack.is(ItemTags.SWORDS)) return type("sword");
        if (stack.is(Items.BOW)) return type("bow");
        if (stack.is(Items.CROSSBOW)) return type("crossbow");
        if (stack.is(Items.TRIDENT)) return type("trident");
        if (stack.is(Items.MACE)) return type("mace");
        if (stack.is(Items.SHIELD)) return type("shield");
        if (stack.is(Items.ELYTRA)) return type("elytra");
        if (stack.is(Items.FISHING_ROD)) return type("fishing_rod");
        if (stack.is(Items.SHEARS)) return type("shears");
        if (stack.is(Items.FLINT_AND_STEEL)) return type("flint_and_steel");
        if (stack.is(Items.BRUSH)) return type("brush");
        if (stack.is(ItemTags.HEAD_ARMOR)) return type("helmet");
        if (stack.is(ItemTags.CHEST_ARMOR)) return type("chestplate");
        if (stack.is(ItemTags.LEG_ARMOR)) return type("leggings");
        if (stack.is(ItemTags.FOOT_ARMOR)) return type("boots");
        return type("item");
    }

    private static Component type(String name) {
        return Component.translatable("hud.vanillatweaks.item_type." + name);
    }
}
