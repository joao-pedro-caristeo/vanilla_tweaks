package com.vanillatweaks.toolmode.client;
import com.vanillatweaks.legacy.Network;
import com.vanillatweaks.autotool.*;
import com.vanillatweaks.toolmode.ToggleToolModePayload;
import net.minecraft.client.Minecraft;
public final class ToolModeClientHandler {
 private static boolean override;
 public static void tick(){
    if(Minecraft.getInstance().player==null||Minecraft.getInstance().getConnection()==null){override=false;return;}
    while(ToolModeKeyMappings.TOGGLE.consumeClick())Network.sendToServer(ToggleToolModePayload.INSTANCE);
    while(ToolModeKeyMappings.CYCLE_AUTO_TOOL.consumeClick())Network.sendToServer(CycleAutoToolPayload.INSTANCE);
    boolean now=ToolModeKeyMappings.DISABLE_AUTO_TOOL.isDown();if(now!=override){override=now;Network.sendToServer(new AutoToolOverridePayload(now));}
 }
}
