package com.vanillatweaks.mixin.client;
import com.vanillatweaks.spyglass.client.SpyglassClientHandler;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MouseHandler.class)
public abstract class SpyglassMouseMixin {
 @Inject(method="onScroll",at=@At("HEAD"),cancellable=true)
 private void vt$scroll(long window,double x,double y,CallbackInfo ci){if(SpyglassClientHandler.scroll(y))ci.cancel();}
}
