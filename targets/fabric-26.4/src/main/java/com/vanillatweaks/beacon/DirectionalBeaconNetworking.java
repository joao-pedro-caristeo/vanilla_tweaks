package com.vanillatweaks.beacon;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import com.vanillatweaks.autotool.*;
import com.vanillatweaks.toolmode.*;
import com.vanillatweaks.fabric.IPayloadContext;
import java.util.function.BiConsumer;
public final class DirectionalBeaconNetworking {
    public static void register(){
        PayloadTypeRegistry.clientboundPlay().register(DirectionalBeaconPayload.TYPE,DirectionalBeaconPayload.STREAM_CODEC);
        server(CycleVillagerTradesPayload.TYPE,CycleVillagerTradesPayload.STREAM_CODEC,CycleVillagerTradesPayload::handle);
        server(InventoryActionPayload.TYPE,InventoryActionPayload.STREAM_CODEC,InventoryActionPayload::handle);
        server(ToggleToolModePayload.TYPE,ToggleToolModePayload.STREAM_CODEC,ToggleToolModePayload::handle);
        server(CycleAutoToolPayload.TYPE,CycleAutoToolPayload.STREAM_CODEC,CycleAutoToolPayload::handle);
        server(AutoToolOverridePayload.TYPE,AutoToolOverridePayload.STREAM_CODEC,AutoToolOverridePayload::handle);
    }
    private static <T extends CustomPacketPayload> void server(CustomPacketPayload.Type<T> type,StreamCodec<RegistryFriendlyByteBuf,T> codec,BiConsumer<T,IPayloadContext> handler){
        PayloadTypeRegistry.serverboundPlay().register(type,codec);
        ServerPlayNetworking.registerGlobalReceiver(type,(payload,context)->handler.accept(payload,new IPayloadContext(context.player())));
    }
}