package com.vanillatweaks.legacy;
import com.vanillatweaks.beacon.*;
import com.vanillatweaks.autotool.*;
import com.vanillatweaks.toolmode.*;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import java.util.function.BiConsumer;
public final class Network {
    public static void register(){
        PlatformNetwork.register(0,DirectionalBeaconPayload.class,DirectionalBeaconPayload.TYPE,DirectionalBeaconPayload.STREAM_CODEC,true,(p,c)->DirectionalBeaconClientCache.accept(p));
        PlatformNetwork.register(1,CycleVillagerTradesPayload.class,CycleVillagerTradesPayload.TYPE,CycleVillagerTradesPayload.STREAM_CODEC,false,CycleVillagerTradesPayload::handle);
        PlatformNetwork.register(2,InventoryActionPayload.class,InventoryActionPayload.TYPE,InventoryActionPayload.STREAM_CODEC,false,InventoryActionPayload::handle);
        PlatformNetwork.register(3,ToggleToolModePayload.class,ToggleToolModePayload.TYPE,ToggleToolModePayload.STREAM_CODEC,false,ToggleToolModePayload::handle);
        PlatformNetwork.register(4,CycleAutoToolPayload.class,CycleAutoToolPayload.TYPE,CycleAutoToolPayload.STREAM_CODEC,false,CycleAutoToolPayload::handle);
        PlatformNetwork.register(5,AutoToolOverridePayload.class,AutoToolOverridePayload.TYPE,AutoToolOverridePayload.STREAM_CODEC,false,AutoToolOverridePayload::handle);
    }
    public static void sendToServer(CustomPacketPayload p){PlatformNetwork.sendToServer(p);}
    public static void sendToPlayersTrackingChunk(ServerLevel level,ChunkPos chunk,CustomPacketPayload p){PlatformNetwork.sendTracking(level,chunk,p);}
}
