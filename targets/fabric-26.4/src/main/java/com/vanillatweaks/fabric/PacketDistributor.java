package com.vanillatweaks.fabric;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
public final class PacketDistributor {
    public static void sendToPlayersTrackingChunk(ServerLevel level,ChunkPos pos,CustomPacketPayload payload){
        for(var player:PlayerLookup.tracking(level,pos)) if(ServerPlayNetworking.canSend(player,payload.type())) ServerPlayNetworking.send(player,payload);
    }
    public static void sendToServer(CustomPacketPayload payload){com.vanillatweaks.fabric.FabricClient.send(payload);}
}