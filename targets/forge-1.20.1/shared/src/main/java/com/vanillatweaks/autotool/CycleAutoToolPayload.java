package com.vanillatweaks.autotool;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.network.FriendlyByteBuf;
import com.vanillatweaks.legacy.StreamCodec;
import com.vanillatweaks.legacy.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.vanillatweaks.legacy.IPayloadContext;
public record CycleAutoToolPayload() implements CustomPacketPayload{
 public static final CycleAutoToolPayload INSTANCE=new CycleAutoToolPayload();public static final Type<CycleAutoToolPayload>TYPE=new Type<>(new ResourceLocation(VanillaTweaks.MOD_ID,"cycle_auto_tool"));public static final StreamCodec<FriendlyByteBuf,CycleAutoToolPayload>STREAM_CODEC=StreamCodec.unit(INSTANCE);
 @Override public Type<? extends CustomPacketPayload>type(){return TYPE;}public static void handle(CycleAutoToolPayload p,IPayloadContext c){if(c.player() instanceof ServerPlayer sp)AutoToolSwapManager.cycle(sp);}
}
