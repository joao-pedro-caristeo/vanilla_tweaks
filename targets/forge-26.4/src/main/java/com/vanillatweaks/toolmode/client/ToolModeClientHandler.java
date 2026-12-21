package com.vanillatweaks.toolmode.client;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.toolmode.ToggleToolModePayload;
import net.minecraftforge.api.distmarker.Dist;


import net.minecraftforge.event.TickEvent.ClientTickEvent;
import com.vanillatweaks.beacon.DirectionalBeaconNetworking;
import com.vanillatweaks.autotool.CycleAutoToolPayload;
import com.vanillatweaks.autotool.AutoToolOverridePayload;

public final class ToolModeClientHandler {
    private static boolean override;
    public static void tick(ClientTickEvent.Post event){
        while(ToolModeKeyMappings.TOGGLE.consumeClick())DirectionalBeaconNetworking.send(ToggleToolModePayload.INSTANCE);
        while(ToolModeKeyMappings.CYCLE_AUTO_TOOL.consumeClick())DirectionalBeaconNetworking.send(CycleAutoToolPayload.INSTANCE);
        boolean now=ToolModeKeyMappings.DISABLE_AUTO_TOOL.isDown();if(now!=override){override=now;DirectionalBeaconNetworking.send(new AutoToolOverridePayload(now));}
    }
    private ToolModeClientHandler(){}
}
