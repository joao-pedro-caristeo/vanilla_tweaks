package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.effects.InventoryTotemLocator;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
abstract class LivingEntityInventoryTotemMixin {
    @Unique private ItemStack vanillatweaks$savedOffhand;
    @Unique private boolean vanillatweaks$borrowedInventoryTotem;
    @Unique private InventoryTotemLocator.Loan vanillatweaks$bundleLoan;

    @Inject(method = "checkTotemDeathProtection", at = @At("HEAD"))
    private void vanillatweaks$borrowInventoryTotem(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!ServerConfig.INVENTORY_TOTEM.get() || !((Object) this instanceof Player player)) return;
        if (player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.TOTEM_OF_UNDYING)
                || player.getItemInHand(InteractionHand.OFF_HAND).is(Items.TOTEM_OF_UNDYING)) return;

        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.is(Items.TOTEM_OF_UNDYING)) {
                vanillatweaks$savedOffhand = player.getOffhandItem();
                vanillatweaks$borrowedInventoryTotem = true;
                // The same stack reference remains in its inventory slot. Vanilla consumes
                // exactly one item and performs all hooks, stats, effects and animation.
                player.setItemSlot(EquipmentSlot.OFFHAND, stack);
                return;
            }
        }

        if (!ServerConfig.BUNDLE_TOTEM_STORAGE.get()) return;

        InventoryTotemLocator.Loan loan = InventoryTotemLocator.findInPlayerBundles(player);
        if (loan == null) loan = InventoryTotemLocator.findInCuriosBundles(player);
        if (loan == null) return;

        vanillatweaks$savedOffhand = player.getOffhandItem();
        vanillatweaks$borrowedInventoryTotem = true;
        vanillatweaks$bundleLoan = loan;
        // The Bundle's contents were already reduced by exactly one totem; if this loan ends up
        // unused (e.g. the damage source bypasses invulnerability below), it is rolled back below.
        player.setItemSlot(EquipmentSlot.OFFHAND, loan.totem());
    }

    @Inject(method = "checkTotemDeathProtection", at = @At("RETURN"))
    private void vanillatweaks$restoreOffhand(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (!vanillatweaks$borrowedInventoryTotem || !((Object) this instanceof Player player)) return;
        boolean consumed = player.getOffhandItem().isEmpty();
        if (!consumed && vanillatweaks$bundleLoan != null) {
            vanillatweaks$bundleLoan.rollback();
        }
        player.setItemSlot(EquipmentSlot.OFFHAND, vanillatweaks$savedOffhand);
        vanillatweaks$savedOffhand = null;
        vanillatweaks$borrowedInventoryTotem = false;
        vanillatweaks$bundleLoan = null;
    }
}
