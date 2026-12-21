package com.vanillatweaks.trim;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class TrimSynergyManager {
    private static final Map<UUID, TrimLoadout> CACHE = new ConcurrentHashMap<>();

    public static TrimLoadout get(ServerPlayer player) {
        if (!ServerConfig.ARMOR_TRIM_SYNERGIES.get()) return TrimLoadout.EMPTY;
        return CACHE.computeIfAbsent(player.getUUID(), id -> TrimLoadout.of(player));
    }

    public static TrimLoadout current(ServerPlayer player) {
        if (!ServerConfig.ARMOR_TRIM_SYNERGIES.get()) return TrimLoadout.EMPTY;
        TrimLoadout loadout = TrimLoadout.of(player);
        CACHE.put(player.getUUID(), loadout);
        return loadout;
    }

    public static void invalidate(ServerPlayer player) { CACHE.remove(player.getUUID()); }
    private TrimSynergyManager() {}
}
