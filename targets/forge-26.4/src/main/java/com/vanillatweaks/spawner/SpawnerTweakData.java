package com.vanillatweaks.spawner;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;

/**
 * Immutable record of every Spawner Tweak modifier applied to a single Mob Spawner.
 * Persisted as a NeoForge data attachment on the spawner's BlockEntity, so it saves
 * and loads with the world exactly like any other block entity data.
 */
public record SpawnerTweakData(Map<Identifier, Integer> applications) {
    public static final SpawnerTweakData EMPTY = new SpawnerTweakData(Map.of());

    public static final Codec<SpawnerTweakData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Identifier.CODEC, Codec.INT).fieldOf("applications").forGetter(SpawnerTweakData::applications)
    ).apply(instance, SpawnerTweakData::new));

    public SpawnerTweakData {
        applications = Collections.unmodifiableMap(new LinkedHashMap<>(applications));
    }

    public int countOf(Identifier modifierId) {
        return applications.getOrDefault(modifierId, 0);
    }

    public boolean isEmpty() {
        return applications.isEmpty();
    }

    public SpawnerTweakData withIncrement(Identifier modifierId) {
        Map<Identifier, Integer> copy = new LinkedHashMap<>(applications);
        copy.merge(modifierId, 1, Integer::sum);
        return new SpawnerTweakData(copy);
    }
}
