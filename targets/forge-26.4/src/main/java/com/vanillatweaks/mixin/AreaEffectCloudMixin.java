package com.vanillatweaks.mixin;
import com.vanillatweaks.trim.TrimPotionContext;
import net.minecraft.world.entity.AreaEffectCloud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(AreaEffectCloud.class)
public abstract class AreaEffectCloudMixin {
    @Inject(method = "tick", at = @At("HEAD")) private void vanillatweaks$start(CallbackInfo ci) { TrimPotionContext.enter(); }
    @Inject(method = "tick", at = @At("RETURN")) private void vanillatweaks$end(CallbackInfo ci) { TrimPotionContext.exit(); }
}
