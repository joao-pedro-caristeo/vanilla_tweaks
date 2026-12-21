package com.vanillatweaks.legacy;
import net.minecraft.resources.ResourceLocation;
public interface CustomPacketPayload {
    record Type<T extends CustomPacketPayload>(ResourceLocation id){}
    Type<? extends CustomPacketPayload> type();
    static <T> StreamCodec<net.minecraft.network.FriendlyByteBuf,T> codec(java.util.function.BiConsumer<T,net.minecraft.network.FriendlyByteBuf> writer,java.util.function.Function<net.minecraft.network.FriendlyByteBuf,T> reader) {
        return new StreamCodec<>() {
            public void encode(net.minecraft.network.FriendlyByteBuf buf,T value){writer.accept(value,buf);}
            public T decode(net.minecraft.network.FriendlyByteBuf buf){return reader.apply(buf);}
        };
    }
}
