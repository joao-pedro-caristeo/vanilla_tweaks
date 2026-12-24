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
@Mixin(GameRenderer.class)
abstract class FovHooks {
    @Inject(method="getFov",at=@At("RETURN"),cancellable=true)
    private void vanillatweaks$fov(Camera camera, float partial, boolean useSetting,CallbackInfoReturnable<Float> cir){
        var event=new ViewportEvent.ComputeFov(cir.getReturnValue());SpyglassClientHandler.adjustFov(event);cir.setReturnValue((float)event.getFOV());
    }
}