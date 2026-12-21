package com.vanillatweaks.legacy;
import net.minecraft.network.FriendlyByteBuf;
public interface StreamCodec<B,T>{
    T decode(B b); void encode(B b,T value);
    static <B,T> StreamCodec<B,T> of(java.util.function.BiConsumer<B,T> encode,java.util.function.Function<B,T> decode){return new StreamCodec<>(){public void encode(B b,T t){encode.accept(b,t);}public T decode(B b){return decode.apply(b);}};}
    static <B,T> StreamCodec<B,T> unit(T value){return new StreamCodec<>() {
        public T decode(B b){return value;} public void encode(B b,T unused){}
    };}
}
