package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.grindstone.GrindstoneDisenchanting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * GrindstoneMenu's result slot (GrindstoneMenu$4, the anonymous Slot with onTake/getExperienceAmount).
 * Vanilla onTake always clears both repair slots and awards XP. When the disenchanting pattern
 * applies (enchanted item + plain Book), replace that with: charge XP levels instead of awarding
 * them, strip only the one enchantment that was previewed, and leave the item/book in place so
 * the next enchantment can be pulled on a subsequent take.
 */
@Mixin(targets = "net.minecraft.world.inventory.GrindstoneMenu$4")
abstract class GrindstoneMenuResultSlotMixin {
    @Shadow(remap = false) @Final GrindstoneMenu field_16780;

    @Inject(method = "onTake", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$disenchantTake(Player player, ItemStack stack, CallbackInfo ci) {
        if (!ServerConfig.GRINDSTONE_DISENCHANTING.get()) return;
        var repairSlots = ((GrindstoneMenuAccessor) (Object) field_16780).vanillatweaks$getRepairSlots();
        ItemStack tool = repairSlots.getItem(0);
        ItemStack additional = repairSlots.getItem(1);
        var pick = GrindstoneDisenchanting.firstEnchantment(tool, additional);
        if (pick == null) return;
        ci.cancel();

        int cost = GrindstoneDisenchanting.removalCost(tool, pick.getKey(), pick.getIntValue());
        if (!player.getAbilities().instabuild) {
            player.giveExperienceLevels(-cost);
        }

        GrindstoneDisenchanting.removeEnchantment(tool, pick.getKey());
        additional.shrink(1);
        repairSlots.setItem(0, tool);
        repairSlots.setItem(1, additional.isEmpty() ? ItemStack.EMPTY : additional);
    }
}
