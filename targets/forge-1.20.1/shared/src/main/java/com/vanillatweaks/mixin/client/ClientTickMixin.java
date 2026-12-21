package com.vanillatweaks.mixin.client;
import com.vanillatweaks.toolmode.client.ToolModeClientHandler;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Minecraft.class)
public abstract class ClientTickMixin {
 @Inject(method="tick",at=@At("TAIL"))
 private void vt$tick(CallbackInfo ci){ToolModeClientHandler.tick();}
}
