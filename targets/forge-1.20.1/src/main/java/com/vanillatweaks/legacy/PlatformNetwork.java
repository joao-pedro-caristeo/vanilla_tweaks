package com.vanillatweaks.legacy;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.*;
import net.minecraftforge.network.simple.SimpleChannel;
import java.util.Optional;
import java.util.function.BiConsumer;
public final class PlatformNetwork {
    private static final SimpleChannel CHANNEL=NetworkRegistry.newSimpleChannel(new ResourceLocation("vanillatweaks","network"),()->"1","1"::equals,"1"::equals);
    public static <T extends CustomPacketPayload> void register(int id,Class<T> cls,CustomPacketPayload.Type<T> type,StreamCodec<FriendlyByteBuf,T> codec,boolean s2c,BiConsumer<T,IPayloadContext> handler){
        CHANNEL.registerMessage(id,cls,(p,b)->codec.encode(b,p),codec::decode,(packet,supplier)->{
            var ctx=supplier.get();
            ctx.enqueueWork(()->handler.accept(packet,new IPayloadContext(ctx.getSender())));
            ctx.setPacketHandled(true);
        },Optional.of(s2c?NetworkDirection.PLAY_TO_CLIENT:NetworkDirection.PLAY_TO_SERVER));
    }
    public static void sendToServer(CustomPacketPayload p){CHANNEL.sendToServer(p);}
    public static void sendTracking(ServerLevel level,ChunkPos chunk,CustomPacketPayload p){CHANNEL.send(PacketDistributor.TRACKING_CHUNK.with(()->level.getChunk(chunk.x,chunk.z)),p);}
}
