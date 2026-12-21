package com.vanillatweaks.mixin;
import com.vanillatweaks.trim.TrimPotionContext;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ThrownSplashPotion.class)
public abstract class ThrownPotionMixin {
    @Inject(method = "onHitAsPotion", at = @At("HEAD")) private void vanillatweaks$start(CallbackInfo ci) { TrimPotionContext.enter(); }
    @Inject(method = "onHitAsPotion", at = @At("RETURN")) private void vanillatweaks$end(CallbackInfo ci) { TrimPotionContext.exit(); }
}
