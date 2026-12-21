package com.vanillatweaks.toolmode.client;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.toolmode.ToggleToolModePayload;
import com.vanillatweaks.fabric.Events.ClientTickEvent;
import com.vanillatweaks.fabric.PacketDistributor;
import com.vanillatweaks.autotool.CycleAutoToolPayload;
import com.vanillatweaks.autotool.AutoToolOverridePayload;

public final class ToolModeClientHandler {
    private static boolean override;
    public static void tick(ClientTickEvent.Post event){
        while(ToolModeKeyMappings.TOGGLE.consumeClick())PacketDistributor.sendToServer(ToggleToolModePayload.INSTANCE);
        while(ToolModeKeyMappings.CYCLE_AUTO_TOOL.consumeClick())PacketDistributor.sendToServer(CycleAutoToolPayload.INSTANCE);
        boolean now=ToolModeKeyMappings.DISABLE_AUTO_TOOL.isDown();if(now!=override){override=now;PacketDistributor.sendToServer(new AutoToolOverridePayload(now));}
    }
    private ToolModeClientHandler(){}
}
