package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.fabric.Events.*;
import com.vanillatweaks.spyglass.client.SpyglassClientHandler;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(MouseHandler.class)
abstract class MouseHooks {
    @Inject(method="onScroll",at=@At("HEAD"),cancellable=true)
    private void vanillatweaks$scroll(long window,double dx,double dy,CallbackInfo ci){
        var event=new InputEvent.MouseScrollingEvent(dy);SpyglassClientHandler.scrollZoom(event);if(event.isCanceled())ci.cancel();
    }
}