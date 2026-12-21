package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.grindstone.GrindstoneDisenchanting;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GrindstoneMenu.class)
abstract class GrindstoneMenuMixin {
    @Inject(method = "computeResult", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$disenchantPreview(ItemStack inputItem, ItemStack additionalItem, CallbackInfoReturnable<ItemStack> cir) {
        if (!ServerConfig.GRINDSTONE_DISENCHANTING.get()) return;
        var pick = GrindstoneDisenchanting.firstEnchantment(inputItem, additionalItem);
        if (pick == null) return;
        cir.setReturnValue(GrindstoneDisenchanting.previewBook(pick.getKey(), pick.getIntValue()));
    }
}
