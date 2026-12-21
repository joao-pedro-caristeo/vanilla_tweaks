package com.vanillatweaks.mixin.client;
import com.vanillatweaks.spyglass.client.SpyglassClientHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(GameRenderer.class)
public abstract class SpyglassFovMixin {
 @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
 private void vt$fov(Camera c,float tick,boolean apply,CallbackInfoReturnable<Double> cir){cir.setReturnValue(SpyglassClientHandler.fov(cir.getReturnValue()));}
}
