package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.fabric.Events.*;
import com.vanillatweaks.spyglass.client.SpyglassClientHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Gui.class)
abstract class CrosshairHooks {
    @Inject(method="renderCrosshair",at=@At("HEAD"),cancellable=true)
    private void vanillatweaks$crosshair(GuiGraphics graphics,DeltaTracker delta,CallbackInfo ci){
        var event=new RenderGuiLayerEvent.Pre();SpyglassClientHandler.hideCrosshair(event);if(event.isCanceled())ci.cancel();
    }
}