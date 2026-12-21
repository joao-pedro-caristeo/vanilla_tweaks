package com.vanillatweaks.mixin;

import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.injection.Coerce;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Set;
import java.util.stream.Collectors;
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
            Holder<Enchantment> enchantment, ItemInstance item, CallbackInfoReturnable<Integer> callback) {
        if (item instanceof ItemStack stack && callback.getReturnValue() > 0
                && !EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, enchantment)) {
            callback.setReturnValue(0);
        }
    }

    @Redirect(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentVisitor;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/ItemEnchantments;entrySet()Ljava/util/Set;"))
    private static Set<Object2IntMap.Entry<Holder<Enchantment>>> vanillatweaks$validItemEffect(
            ItemEnchantments enchantments, ItemStack stack, @Coerce Object visitor) {
        return filter(enchantments, stack);
    }

    @Redirect(method = "runIterationOnItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/enchantment/EnchantmentHelper$EnchantmentInSlotVisitor;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/ItemEnchantments;entrySet()Ljava/util/Set;"))
    private static Set<Object2IntMap.Entry<Holder<Enchantment>>> vanillatweaks$validEquippedEffect(
            ItemEnchantments enchantments, ItemStack stack, EquipmentSlot slot, LivingEntity entity, @Coerce Object visitor) {
        return filter(enchantments, stack);
    }

    private static Set<Object2IntMap.Entry<Holder<Enchantment>>> filter(ItemEnchantments enchantments, ItemStack stack) {
        return enchantments.entrySet().stream().filter(entry ->
                EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, entry.getKey()))
                .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }
}
