package com.vanillatweaks.fabric;
import com.vanillatweaks.beacon.*;
import com.vanillatweaks.config.ClientConfig;
import com.vanillatweaks.spyglass.client.*;
import com.vanillatweaks.toolmode.ToolModeTooltipHandler;
import com.vanillatweaks.toolmode.client.*;
import com.vanillatweaks.trim.TrimTooltipHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.resources.Identifier;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
public final class FabricClient implements ClientModInitializer {
    public void onInitializeClient(){
        ClientConfig.SPEC.load(FabricLoader.getInstance().getConfigDir().resolve("vanillatweaks-client.properties"));
        SpyglassClientRegistration.register();
        ToolModeKeyMappings.register(new Events.RegisterKeyMappingsEvent());
        ClientTickEvents.END_CLIENT_TICK.register(client->ToolModeClientHandler.tick(new Events.ClientTickEvent.Post()));
        ClientPlayNetworking.registerGlobalReceiver(DirectionalBeaconPayload.TYPE,(payload,context)->DirectionalBeaconClientCache.accept(payload));
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("vanillatweaks","scope"),SpyglassClientHandler::renderQuickScope);
        ItemTooltipCallback.EVENT.register((stack,context,flag,lines)-> {
            var event=new Events.ItemTooltipEvent(Minecraft.getInstance().player,stack,lines);
            TrimTooltipHandler.tooltip(event);
            ToolModeTooltipHandler.tooltip(event);
        });
    }
    public static void send(CustomPacketPayload payload){
        if(ClientPlayNetworking.canSend(payload.type()))ClientPlayNetworking.send(payload);
    }
}