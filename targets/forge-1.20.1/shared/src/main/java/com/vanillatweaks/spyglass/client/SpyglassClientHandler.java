package com.vanillatweaks.spyglass.client;
import com.vanillatweaks.config.ClientConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
public final class SpyglassClientHandler {
 private static double zoom=.10;
 private static final ResourceLocation SCOPE=new ResourceLocation("textures/misc/spyglass_scope.png");
 public static boolean quick(){Minecraft mc=Minecraft.getInstance();return ClientConfig.SPYGLASS_IMPROVEMENTS.get()&&mc.player!=null&&mc.screen==null&&mc.options.getCameraType().isFirstPerson()&&!mc.player.isScoping()&&SpyglassClientRegistration.QUICK_SPYGLASS.isDown()&&EquippedSpyglassLookup.hasSpyglass(mc.player);}
 public static boolean scoped(){Minecraft mc=Minecraft.getInstance();return ClientConfig.SPYGLASS_IMPROVEMENTS.get()&&mc.player!=null&&mc.options.getCameraType().isFirstPerson()&&(quick()||mc.player.isScoping());}
 public static double fov(double vanilla){if(!scoped())return vanilla;return quick()?vanilla*zoom:vanilla*zoom/.10;}
 public static boolean scroll(double delta){if(!scoped()||delta==0)return false;double min=ClientConfig.SPYGLASS_MINIMUM_FOV_MULTIPLIER.get(),max=ClientConfig.SPYGLASS_MAXIMUM_FOV_MULTIPLIER.get();zoom=Mth.clamp(zoom-Math.signum(delta)*(max-min)/ClientConfig.SPYGLASS_ZOOM_STEPS.get(),min,max);return true;}
 public static void render(GuiGraphics graphics){
    if(!quick())return;
    int size=Mth.floor(Math.min(graphics.guiWidth(),graphics.guiHeight())*1.125F);
    int left=(graphics.guiWidth()-size)/2,top=(graphics.guiHeight()-size)/2;
    graphics.blit(SCOPE,left,top,0,0,size,size,size,size);
    graphics.fill(0,0,graphics.guiWidth(),top,0xFF000000);graphics.fill(0,top+size,graphics.guiWidth(),graphics.guiHeight(),0xFF000000);
    graphics.fill(0,top,left,top+size,0xFF000000);graphics.fill(left+size,top,graphics.guiWidth(),top+size,0xFF000000);
 }
}
