package com.vanillatweaks.beacon;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import com.vanillatweaks.beacon.DirectionalBeaconNetworking;
import java.util.Map;
import java.util.WeakHashMap;

public final class DirectionalBeaconCache {
    private static final Map<BeaconBlockEntity, Integer> HASHES = new WeakHashMap<>();

    public static void tick(ServerLevel level, BeaconBlockEntity beacon) {
        if (!ServerConfig.DIRECTIONAL_BEACON.get() || level.getGameTime() % 10 != 0) return;
        DirectionalBeaconPath path = DirectionalBeaconPathCalculator.calculate(level, beacon);
        boolean redirected = path.segments().stream().anyMatch(segment -> segment.redirector() != null);
        if (!redirected) path = new DirectionalBeaconPath(path.beaconPos(), java.util.List.of());
        int hash = path.segments().hashCode();
        Integer previous = HASHES.put(beacon, hash);
        if (previous == null || previous != hash || level.getGameTime() % 100 == 0) {
            DirectionalBeaconNetworking.sendToTrackingChunk(level, ChunkPos.containing(beacon.getBlockPos()),
                    new DirectionalBeaconPayload(path.beaconPos(), path.segments()));
        }
    }
    private DirectionalBeaconCache() {}
}
