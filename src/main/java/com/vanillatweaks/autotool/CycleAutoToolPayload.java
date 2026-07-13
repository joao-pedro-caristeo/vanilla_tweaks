package com.vanillatweaks.autotool;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record CycleAutoToolPayload() implements CustomPacketPayload{
 public static final CycleAutoToolPayload INSTANCE=new CycleAutoToolPayload();public static final Type<CycleAutoToolPayload>TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID,"cycle_auto_tool"));public static final StreamCodec<RegistryFriendlyByteBuf,CycleAutoToolPayload>STREAM_CODEC=StreamCodec.unit(INSTANCE);
 @Override public Type<? extends CustomPacketPayload>type(){return TYPE;}public static void handle(CycleAutoToolPayload p,IPayloadContext c){if(c.player() instanceof ServerPlayer sp)AutoToolSwapManager.cycle(sp);}
}
