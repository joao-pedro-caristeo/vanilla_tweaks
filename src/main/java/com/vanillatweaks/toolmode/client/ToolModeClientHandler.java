package com.vanillatweaks.toolmode.client;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.toolmode.ToggleToolModePayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import com.vanillatweaks.autotool.CycleAutoToolPayload;
import com.vanillatweaks.autotool.AutoToolOverridePayload;

@EventBusSubscriber(modid=VanillaTweaks.MOD_ID,value=Dist.CLIENT)
public final class ToolModeClientHandler {
    private static boolean override;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        while(ToolModeKeyMappings.TOGGLE.consumeClick())PacketDistributor.sendToServer(ToggleToolModePayload.INSTANCE);
        while(ToolModeKeyMappings.CYCLE_AUTO_TOOL.consumeClick())PacketDistributor.sendToServer(CycleAutoToolPayload.INSTANCE);
        boolean now=ToolModeKeyMappings.DISABLE_AUTO_TOOL.isDown();if(now!=override){override=now;PacketDistributor.sendToServer(new AutoToolOverridePayload(now));}
    }
    private ToolModeClientHandler(){}
}
