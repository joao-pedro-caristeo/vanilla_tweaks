package com.vanillatweaks.toolmode;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record ToggleToolModePayload() implements CustomPacketPayload {
    public static final ToggleToolModePayload INSTANCE=new ToggleToolModePayload();
    public static final Type<ToggleToolModePayload> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID,"toggle_tool_mode"));
    public static final StreamCodec<RegistryFriendlyByteBuf,ToggleToolModePayload> STREAM_CODEC=StreamCodec.unit(INSTANCE);
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(ToggleToolModePayload payload, IPayloadContext context){
        if(context.player() instanceof ServerPlayer player)ToolModeHandler.toggle(player,player.getMainHandItem());
    }
}
