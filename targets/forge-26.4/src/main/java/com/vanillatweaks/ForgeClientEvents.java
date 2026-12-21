package com.vanillatweaks;

import com.vanillatweaks.spyglass.client.SpyglassClientRegistration;
import com.vanillatweaks.spyglass.client.SpyglassClientHandler;
import com.vanillatweaks.toolmode.ToolModeTooltipHandler;
import com.vanillatweaks.toolmode.client.ToolModeClientHandler;
import com.vanillatweaks.toolmode.client.ToolModeKeyMappings;
import com.vanillatweaks.trim.TrimTooltipHandler;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent.ClientTickEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

final class ForgeClientEvents {
    static void register() {
        RegisterKeyMappingsEvent.BUS.addListener(SpyglassClientRegistration::registerKeys);
        RegisterKeyMappingsEvent.BUS.addListener(ToolModeKeyMappings::register);
        AddGuiOverlayLayersEvent.BUS.addListener(SpyglassClientRegistration::registerLayers);
        ViewportEvent.ComputeFov.BUS.addListener(SpyglassClientHandler::adjustFov);
        InputEvent.MouseScrollingEvent.BUS.addListener(SpyglassClientHandler::scrollZoom);
        ClientTickEvent.Post.BUS.addListener(ToolModeClientHandler::tick);
        ItemTooltipEvent.BUS.addListener(TrimTooltipHandler::tooltip);
        ItemTooltipEvent.BUS.addListener(ToolModeTooltipHandler::tooltip);
    }
    private ForgeClientEvents() {}
}
