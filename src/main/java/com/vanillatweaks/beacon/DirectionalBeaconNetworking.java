package com.vanillatweaks.beacon;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import com.vanillatweaks.toolmode.ToggleToolModePayload;
import com.vanillatweaks.autotool.CycleAutoToolPayload;
import com.vanillatweaks.autotool.AutoToolOverridePayload;

public final class DirectionalBeaconNetworking {
    public static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(DirectionalBeaconPayload.TYPE, DirectionalBeaconPayload.STREAM_CODEC,
                (payload, context) -> DirectionalBeaconClientCache.accept(payload));
        registrar.playToServer(CycleVillagerTradesPayload.TYPE, CycleVillagerTradesPayload.STREAM_CODEC,
                CycleVillagerTradesPayload::handle);
        registrar.playToServer(InventoryActionPayload.TYPE, InventoryActionPayload.STREAM_CODEC,
                InventoryActionPayload::handle);
        registrar.playToServer(ToggleToolModePayload.TYPE,ToggleToolModePayload.STREAM_CODEC,ToggleToolModePayload::handle);
        registrar.playToServer(CycleAutoToolPayload.TYPE,CycleAutoToolPayload.STREAM_CODEC,CycleAutoToolPayload::handle);
        registrar.playToServer(AutoToolOverridePayload.TYPE,AutoToolOverridePayload.STREAM_CODEC,AutoToolOverridePayload::handle);
    }
    private DirectionalBeaconNetworking() {}
}
