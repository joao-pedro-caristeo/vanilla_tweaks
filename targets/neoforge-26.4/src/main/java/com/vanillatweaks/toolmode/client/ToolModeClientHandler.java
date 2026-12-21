package com.vanillatweaks.toolmode.client;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.toolmode.ToggleToolModePayload;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import com.vanillatweaks.autotool.CycleAutoToolPayload;
import com.vanillatweaks.autotool.AutoToolOverridePayload;

@EventBusSubscriber(modid=VanillaTweaks.MOD_ID,value=Dist.CLIENT)
public final class ToolModeClientHandler {
    private static boolean override;
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        while(ToolModeKeyMappings.TOGGLE.consumeClick())ClientPacketDistributor.sendToServer(ToggleToolModePayload.INSTANCE);
        while(ToolModeKeyMappings.CYCLE_AUTO_TOOL.consumeClick())ClientPacketDistributor.sendToServer(CycleAutoToolPayload.INSTANCE);
        boolean now=ToolModeKeyMappings.DISABLE_AUTO_TOOL.isDown();if(now!=override){override=now;ClientPacketDistributor.sendToServer(new AutoToolOverridePayload(now));}
    }
    private ToolModeClientHandler(){}
}
