package com.vanillatweaks.legacy;
import net.fabricmc.fabric.api.networking.v1.*;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.FriendlyByteBuf;
import java.util.*;
import java.util.function.BiConsumer;
public final class PlatformNetwork {
    private record Handler<T extends CustomPacketPayload>(CustomPacketPayload.Type<T> type,StreamCodec<FriendlyByteBuf,T> codec,BiConsumer<T,IPayloadContext> handler){}
    private static final Map<CustomPacketPayload.Type<?>,Handler<?>> MESSAGES=new HashMap<>();
    private static final List<Handler<?>> S2C=new ArrayList<>();
    public static <T extends CustomPacketPayload> void register(int id,Class<T> cls,CustomPacketPayload.Type<T> type,StreamCodec<FriendlyByteBuf,T> codec,boolean s2c,BiConsumer<T,IPayloadContext> handler){
        Handler<T> entry=new Handler<>(type,codec,handler);MESSAGES.put(type,entry);
        if(s2c) S2C.add(entry);
        else ServerPlayNetworking.registerGlobalReceiver(type.id(),(server,player,net,buf,sender)->{
            T packet=codec.decode(buf);server.execute(()->handler.accept(packet,new IPayloadContext(player)));
        });
    }
    public static void initClient(){for(Handler<?> handler:S2C)registerClient(handler);}
    private static <T extends CustomPacketPayload> void registerClient(Handler<T> h){
        ClientPlayNetworking.registerGlobalReceiver(h.type.id(),(client,net,buf,sender)->{
            T packet=h.codec.decode(buf);client.execute(()->h.handler.accept(packet,new IPayloadContext(null)));
        });
    }
    @SuppressWarnings("unchecked")
    private static FriendlyByteBuf encode(CustomPacketPayload p){FriendlyByteBuf buf=PacketByteBufs.create();((Handler<CustomPacketPayload>)MESSAGES.get(p.type())).codec.encode(buf,p);return buf;}
    public static void sendToServer(CustomPacketPayload p){ClientPlayNetworking.send(p.type().id(),encode(p));}
    public static void sendTracking(ServerLevel level,ChunkPos chunk,CustomPacketPayload p){for(var player:PlayerLookup.tracking(level,chunk))ServerPlayNetworking.send(player,p.type().id(),encode(p));}
}
