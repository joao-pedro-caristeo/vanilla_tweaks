package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.PowderSnowBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PowderSnowBlock.class)
abstract class PowderSnowBlockMixin {
    @Inject(method = "canEntityWalkOnPowderSnow", at = @At("HEAD"), cancellable = true)
    private static void vanillatweaks$frostWalker(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!ServerConfig.FROST_WALKER_POWDER_SNOW.get() || !(entity instanceof LivingEntity living)) return;
        var registry = living.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        if (EnchantmentHelper.getItemEnchantmentLevel(registry.getOrThrow(Enchantments.FROST_WALKER), living.getItemBySlot(EquipmentSlot.FEET)) > 0)
            cir.setReturnValue(true);
    }
}
