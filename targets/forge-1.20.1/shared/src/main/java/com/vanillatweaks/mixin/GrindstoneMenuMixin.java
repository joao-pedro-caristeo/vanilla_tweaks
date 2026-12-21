package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.grindstone.GrindstoneDisenchanting;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GrindstoneMenu.class)
abstract class GrindstoneMenuMixin {
    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$disenchantPreview(CallbackInfo ci) {
        if (!ServerConfig.GRINDSTONE_DISENCHANTING.get()) return;
        var accessor=(GrindstoneMenuAccessor)(Object)this;
        var input=accessor.vanillatweaks$getRepairSlots();
        var pick=GrindstoneDisenchanting.firstEnchantment(input.getItem(0),input.getItem(1));
        if (pick == null) return;
        accessor.vt$resultSlots().setItem(0,GrindstoneDisenchanting.previewBook(pick.getKey(),pick.getValue()));
        ((GrindstoneMenu)(Object)this).broadcastChanges();
        ci.cancel();
    }
}
