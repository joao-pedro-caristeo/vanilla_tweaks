package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class AnimalArmorEnchantingMixin {
    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$horseArmorIsEnchantable(CallbackInfoReturnable<Boolean> callback) {
        ItemStack self = (ItemStack) (Object) this;
        if (ServerConfig.MOUNT_IMPROVEMENTS.get() && ServerConfig.HORSE_ARMOR_ENCHANTMENTS.get()
                && EnchantmentCompatibilityRegistry.isHorseArmor(self)) callback.setReturnValue(true);
    }
}
