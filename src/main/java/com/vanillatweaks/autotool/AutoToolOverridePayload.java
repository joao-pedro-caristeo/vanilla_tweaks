package com.vanillatweaks.autotool;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.network.RegistryFriendlyByteBuf;import net.minecraft.network.codec.StreamCodec;import net.minecraft.network.protocol.common.custom.CustomPacketPayload;import net.minecraft.resources.ResourceLocation;import net.minecraft.server.level.ServerPlayer;import net.neoforged.neoforge.network.handling.IPayloadContext;
public record AutoToolOverridePayload(boolean disabled)implements CustomPacketPayload{
 public static final Type<AutoToolOverridePayload>TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID,"auto_tool_override"));public static final StreamCodec<RegistryFriendlyByteBuf,AutoToolOverridePayload>STREAM_CODEC=CustomPacketPayload.codec((p,b)->b.writeBoolean(p.disabled),b->new AutoToolOverridePayload(b.readBoolean()));@Override public Type<? extends CustomPacketPayload>type(){return TYPE;}public static void handle(AutoToolOverridePayload p,IPayloadContext c){if(c.player()instanceof ServerPlayer sp)AutoToolSwapManager.setOverride(sp,p.disabled);}
}
