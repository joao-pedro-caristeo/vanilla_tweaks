package com.vanillatweaks.mixin;

import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keeps invalid legacy enchantments stored, but excludes them from gameplay evaluation. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperValidityMixin {
    @Inject(method = "getItemEnchantmentLevel", at = @At("RETURN"), cancellable = true)
    private static void vanillatweaks$invalidLegacyLevel(
            Holder<Enchantment> enchantment, ItemStack stack, CallbackInfoReturnable<Integer> callback) {
        if (callback.getReturnValue() > 0
                && !EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, enchantment)) {
            callback.setReturnValue(0);
        }
    }

    @Redirect(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;accept(Lnet/minecraft/core/Holder;I)V"))
    private static void vanillatweaks$validItemEffect(EnchantmentHelper.EnchantmentVisitor visitor,
                                                      Holder<Enchantment> enchantment, int level,
                                                      ItemStack stack,
                                                      EnchantmentHelper.EnchantmentVisitor originalVisitor) {
        if (EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, enchantment))
            visitor.accept(enchantment, level);
    }

    @Redirect(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;accept(Lnet/minecraft/core/Holder;ILnet/minecraft/world/item/enchantment/EnchantedItemInUse;)V"))
    private static void vanillatweaks$validEquippedEffect(EnchantmentHelper.EnchantmentInSlotVisitor visitor,
                                                          Holder<Enchantment> enchantment, int level,
                                                          EnchantedItemInUse inUse, ItemStack stack,
                                                          EquipmentSlot slot, LivingEntity entity,
                                                          EnchantmentHelper.EnchantmentInSlotVisitor originalVisitor) {
        if (EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(inUse.itemStack(), enchantment))
            visitor.accept(enchantment, level, inUse);
    }
}
