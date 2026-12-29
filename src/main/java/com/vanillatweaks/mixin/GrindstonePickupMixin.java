package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.grindstone.GrindstoneDisenchanting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Keeps the extracted Enchanted Book in the Grindstone result slot until the player has the
 * experience levels it costs. mayPickup guards every way out of the slot (click, shift-click,
 * number-key swap, drop), so nothing is taken or charged when the player cannot pay.
 * Creative players are never blocked, matching the charge in GrindstoneMenuResultSlotMixin.
 */
@Mixin(Slot.class)
abstract class GrindstonePickupMixin {
    @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$requireLevels(Player player, CallbackInfoReturnable<Boolean> cir) {
        if (!ServerConfig.GRINDSTONE_DISENCHANTING.get() || player.getAbilities().instabuild) return;
        if (!(player.containerMenu instanceof GrindstoneMenu menu) || menu.getSlot(2) != (Object) this) return;
        var repairSlots = ((GrindstoneMenuAccessor) (Object) menu).vanillatweaks$getRepairSlots();
        var pick = GrindstoneDisenchanting.firstEnchantment(repairSlots.getItem(0), repairSlots.getItem(1));
        if (pick == null) return;
        if (player.experienceLevel < GrindstoneDisenchanting.removalCost(repairSlots.getItem(0), pick.getKey(), pick.getIntValue())) {
            cir.setReturnValue(false);
        }
    }
}
