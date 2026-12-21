package com.vanillatweaks;
import com.vanillatweaks.legacy.*;
import com.vanillatweaks.trim.TrimTooltipHandler;
import com.vanillatweaks.toolmode.ToolModeTooltipHandler;
import com.vanillatweaks.toolmode.client.ToolModeKeyMappings;
import com.vanillatweaks.spyglass.client.SpyglassClientRegistration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.client.Minecraft;
public final class FabricClientEvents implements ClientModInitializer {
 public void onInitializeClient(){
    PlatformNetwork.initClient();
    KeyBindingHelper.registerKeyBinding(SpyglassClientRegistration.QUICK_SPYGLASS);
    KeyBindingHelper.registerKeyBinding(ToolModeKeyMappings.TOGGLE);
    KeyBindingHelper.registerKeyBinding(ToolModeKeyMappings.CYCLE_AUTO_TOOL);
    KeyBindingHelper.registerKeyBinding(ToolModeKeyMappings.DISABLE_AUTO_TOOL);
    ItemTooltipCallback.EVENT.register((stack,flag,lines)->{var e=new Events.ItemTooltipEvent(Minecraft.getInstance().player,stack,lines);TrimTooltipHandler.tooltip(e);ToolModeTooltipHandler.tooltip(e);});
 }
}
