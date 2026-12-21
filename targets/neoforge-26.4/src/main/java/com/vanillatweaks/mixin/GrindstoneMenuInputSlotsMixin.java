package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.grindstone.GrindstoneDisenchanting;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Grindstone's two repair slots (GrindstoneMenu$2 / $3, one per anonymous Slot in the
 * constructor) normally reject a plain Book. Allow it when disenchanting is enabled so it can
 * be placed alongside an enchanted item to start pulling enchantments off one at a time.
 */
@Mixin(targets = {"net.minecraft.world.inventory.GrindstoneMenu$2", "net.minecraft.world.inventory.GrindstoneMenu$3"})
abstract class GrindstoneMenuInputSlotsMixin {
    @Inject(method = "mayPlace", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$allowPlainBook(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (ServerConfig.GRINDSTONE_DISENCHANTING.get() && GrindstoneDisenchanting.isPlainBook(stack)) {
            cir.setReturnValue(true);
        }
    }
}
