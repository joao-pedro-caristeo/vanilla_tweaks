package com.vanillatweaks.mixin.client;
import com.vanillatweaks.spyglass.client.SpyglassClientHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Gui.class)
public abstract class SpyglassCrosshairMixin {
    @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
    private void vanillatweaks$hideCrosshair(GuiGraphics graphics, net.minecraft.client.DeltaTracker delta, CallbackInfo ci) {
        if(SpyglassClientHandler.isAnyScoping()) ci.cancel();
    }
}
