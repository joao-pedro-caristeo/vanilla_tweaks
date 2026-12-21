package com.vanillatweaks.beacon;

import net.minecraft.core.BlockPos;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class DirectionalBeaconClientCache {
    private static final Map<BlockPos, DirectionalBeaconPath> PATHS = new ConcurrentHashMap<>();
    public static void accept(DirectionalBeaconPayload payload) {
        if (payload.segments().isEmpty()) PATHS.remove(payload.beaconPos());
        else PATHS.put(payload.beaconPos(), new DirectionalBeaconPath(payload.beaconPos(), payload.segments()));
    }
    public static DirectionalBeaconPath get(BlockPos pos) { return PATHS.get(pos); }
    private DirectionalBeaconClientCache() {}
}
