package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AnimalArmorItem.class)
public abstract class AnimalArmorEnchantingMixin {
    @Inject(method = "isEnchantable", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$horseArmorIsEnchantable(ItemStack stack, CallbackInfoReturnable<Boolean> callback) {
        AnimalArmorItem self = (AnimalArmorItem) (Object) this;
        if (ServerConfig.MOUNT_IMPROVEMENTS.get() && ServerConfig.HORSE_ARMOR_ENCHANTMENTS.get()
                && self.getBodyType() == AnimalArmorItem.BodyType.EQUESTRIAN) callback.setReturnValue(true);
    }
}
