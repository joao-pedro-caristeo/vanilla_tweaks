package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import org.apache.commons.lang3.math.Fraction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla behavior being changed: {@code BundleContents#getWeight(ItemStack)} hardcodes every
 * item's Bundle "weight" to {@code 1 / stack.getMaxStackSize()}, with no event or extension
 * point to override it per item. Totem of Undying has a max stack size of 1, so under that
 * formula a single totem would already fill an entire Bundle (weight 1/1 = 64/64 capacity).
 *
 * Why NeoForge hooks were insufficient: NeoForge exposes no item extension point or event for
 * Bundle content weight; the calculation is a private static helper used uniformly by
 * insertion ({@code tryInsert}), removal ({@code removeOne}) and weight recomputation.
 *
 * What is intercepted: {@code BundleContents#getWeight(ItemStack)}, HEAD injection,
 * cancellable. Only Totem of Undying is affected; every other item (including modded items,
 * nested Bundles and Beehives) keeps the exact vanilla weight formula untouched, so
 * compatibility with other mods' Bundle-weight behavior is fully preserved. Because every
 * Bundle interaction (drag-and-drop, shift-click, tooltip fullness) reads this same method,
 * the whole vanilla Bundle storage and its Data Components are reused as-is.
 */
@Mixin(BundleContents.class)
abstract class BundleContentsMixin {
    @Inject(method = "getWeight", at = @At("HEAD"), cancellable = true)
    private static void vanillatweaks$totemWeight(net.minecraft.world.item.ItemInstance stack, CallbackInfoReturnable<com.mojang.serialization.DataResult<Fraction>> cir) {
        if (ServerConfig.BUNDLE_TOTEM_STORAGE.get() && stack.is(Items.TOTEM_OF_UNDYING)) {
            cir.setReturnValue(com.mojang.serialization.DataResult.success(Fraction.getFraction(1, 4)));
        }
    }
}
