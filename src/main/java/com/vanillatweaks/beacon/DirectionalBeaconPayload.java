package com.vanillatweaks.beacon;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.List;

public record DirectionalBeaconPayload(BlockPos beaconPos, List<DirectionalBeaconSegment> segments) implements CustomPacketPayload {
    public static final Type<DirectionalBeaconPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "directional_beacon_path"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DirectionalBeaconPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override public DirectionalBeaconPayload decode(RegistryFriendlyByteBuf buf) {
            BlockPos beacon = buf.readBlockPos();
            int size = Math.min(buf.readVarInt(), 128);
            List<DirectionalBeaconSegment> segments = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                BlockPos start = buf.readBlockPos();
                Direction direction = buf.readEnum(Direction.class);
                int length = buf.readVarInt();
                int color = buf.readInt();
                boolean visible = buf.readBoolean();
                BlockPos redirect = buf.readBoolean() ? buf.readBlockPos() : null;
                segments.add(new DirectionalBeaconSegment(start, direction, length, color, visible, redirect));
            }
            return new DirectionalBeaconPayload(beacon, List.copyOf(segments));
        }
        @Override public void encode(RegistryFriendlyByteBuf buf, DirectionalBeaconPayload payload) {
            buf.writeBlockPos(payload.beaconPos);
            buf.writeVarInt(payload.segments.size());
            for (DirectionalBeaconSegment segment : payload.segments) {
                buf.writeBlockPos(segment.start());
                buf.writeEnum(segment.direction());
                buf.writeVarInt(segment.length());
                buf.writeInt(segment.color());
                buf.writeBoolean(segment.visible());
                buf.writeBoolean(segment.redirector() != null);
                if (segment.redirector() != null) buf.writeBlockPos(segment.redirector());
            }
        }
    };
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
}
