package com.vanillatweaks.mixin;
import com.vanillatweaks.trim.TrimPotionContext;
import net.minecraft.world.item.PotionItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(PotionItem.class)
public abstract class PotionItemMixin {
    @Inject(method = "finishUsingItem", at = @At("HEAD")) private void vanillatweaks$start(CallbackInfoReturnable<?> ci) { TrimPotionContext.enter(); }
    @Inject(method = "finishUsingItem", at = @At("RETURN")) private void vanillatweaks$end(CallbackInfoReturnable<?> ci) { TrimPotionContext.exit(); }
}
