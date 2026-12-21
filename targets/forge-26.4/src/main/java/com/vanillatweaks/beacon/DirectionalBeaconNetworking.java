package com.vanillatweaks.beacon;

import com.vanillatweaks.toolmode.ToggleToolModePayload;
import com.vanillatweaks.autotool.CycleAutoToolPayload;
import com.vanillatweaks.autotool.AutoToolOverridePayload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.network.CustomPayloadEvent;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import java.util.function.BiConsumer;

public final class DirectionalBeaconNetworking {
    private static final SimpleChannel CHANNEL = ChannelBuilder.named("vanillatweaks:main").networkProtocolVersion(1).simpleChannel();

    public static void register() {
        CHANNEL.messageBuilder(DirectionalBeaconPayload.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder((payload, buf) -> DirectionalBeaconPayload.STREAM_CODEC.encode(buf, payload))
                .decoder(DirectionalBeaconPayload.STREAM_CODEC::decode)
                .consumerMainThread((payload, context) -> DirectionalBeaconClientCache.accept(payload)).add();
        registerServer(CycleVillagerTradesPayload.class, CycleVillagerTradesPayload.STREAM_CODEC, CycleVillagerTradesPayload::handle);
        registerServer(InventoryActionPayload.class, InventoryActionPayload.STREAM_CODEC, InventoryActionPayload::handle);
        registerServer(ToggleToolModePayload.class, ToggleToolModePayload.STREAM_CODEC, ToggleToolModePayload::handle);
        registerServer(CycleAutoToolPayload.class, CycleAutoToolPayload.STREAM_CODEC, CycleAutoToolPayload::handle);
        registerServer(AutoToolOverridePayload.class, AutoToolOverridePayload.STREAM_CODEC, AutoToolOverridePayload::handle);
        CHANNEL.build();
    }

    private static <T> void registerServer(Class<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec,
            BiConsumer<T, CustomPayloadEvent.Context> handler) {
        CHANNEL.messageBuilder(type, NetworkDirection.PLAY_TO_SERVER)
                .encoder((payload, buf) -> codec.encode(buf, payload)).decoder(codec::decode)
                .consumerMainThread(handler).add();
    }

    public static void send(Object payload) {
        if (net.minecraft.client.Minecraft.getInstance().getConnection() != null)
            CHANNEL.send(payload, PacketDistributor.SERVER.noArg());
    }

    public static void sendToTrackingChunk(ServerLevel level, ChunkPos pos, DirectionalBeaconPayload payload) {
        var chunk = level.getChunkSource().getChunkNow(pos.x(), pos.z());
        if (chunk != null) CHANNEL.send(payload, PacketDistributor.TRACKING_CHUNK.with(chunk));
    }
    private DirectionalBeaconNetworking() {}
}
