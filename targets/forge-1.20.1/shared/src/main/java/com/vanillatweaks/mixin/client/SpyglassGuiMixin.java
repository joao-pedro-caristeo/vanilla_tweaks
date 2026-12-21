package com.vanillatweaks.mixin.client;
import com.vanillatweaks.spyglass.client.SpyglassClientHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Gui.class)
public abstract class SpyglassGuiMixin {
 @Inject(method="render",at=@At("TAIL"))
 private void vt$render(GuiGraphics graphics,float tick,CallbackInfo ci){SpyglassClientHandler.render(graphics);}
 @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
 private void vt$crosshair(GuiGraphics graphics,CallbackInfo ci){if(SpyglassClientHandler.scoped())ci.cancel();}
}
