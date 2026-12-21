package com.vanillatweaks.mixin;

import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import java.util.Collection;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.ItemStack;
import java.util.stream.Stream;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperCompatibilityMixin {
    @Inject(method = "filterCompatibleEnchantments", at = @At("HEAD"), cancellable = true)
    private static void vanillatweaks$filterCompatibleEnchantments(
            List<EnchantmentInstance> candidates, EnchantmentInstance selected, CallbackInfo callback) {
        candidates.removeIf(candidate -> !EnchantmentCompatibilityRegistry.compatible(
                selected.enchantment(), candidate.enchantment()));
        callback.cancel();
    }

    @Inject(method = "isEnchantmentCompatible", at = @At("HEAD"), cancellable = true)
    private static void vanillatweaks$isEnchantmentCompatible(
            Collection<Holder<Enchantment>> current,
            Holder<Enchantment> candidate,
            CallbackInfoReturnable<Boolean> callback) {
        callback.setReturnValue(current.stream()
                .allMatch(existing -> EnchantmentCompatibilityRegistry.compatible(existing, candidate)));
    }

    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void vanillatweaks$validateTableResults(
            int level, ItemStack stack, Stream<Holder<Enchantment>> possible,
            CallbackInfoReturnable<List<EnchantmentInstance>> callback) {
        callback.getReturnValue().removeIf(result ->
                !EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, result.enchantment()));
    }
}
