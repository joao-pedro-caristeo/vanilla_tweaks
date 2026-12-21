package com.vanillatweaks.toolmode;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.network.FriendlyByteBuf;
import com.vanillatweaks.legacy.StreamCodec;
import com.vanillatweaks.legacy.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import com.vanillatweaks.legacy.IPayloadContext;

public record ToggleToolModePayload() implements CustomPacketPayload {
    public static final ToggleToolModePayload INSTANCE=new ToggleToolModePayload();
    public static final Type<ToggleToolModePayload> TYPE=new Type<>(new ResourceLocation(VanillaTweaks.MOD_ID,"toggle_tool_mode"));
    public static final StreamCodec<FriendlyByteBuf,ToggleToolModePayload> STREAM_CODEC=StreamCodec.unit(INSTANCE);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ToggleToolModePayload payload, IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)ToolModeHandler.toggle(player,player.getMainHandItem());
    }
}
