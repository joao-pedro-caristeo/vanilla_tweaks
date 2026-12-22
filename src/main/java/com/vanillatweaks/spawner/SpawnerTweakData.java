package com.vanillatweaks.spawner;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Collections;

/** Legacy spawner upgrade metadata retained for world and item compatibility. */
public record SpawnerTweakData(Map<ResourceLocation, Integer> applications) {
    public static final SpawnerTweakData EMPTY = new SpawnerTweakData(Map.of());

    public static final Codec<SpawnerTweakData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(ResourceLocation.CODEC, Codec.INT).fieldOf("applications").forGetter(SpawnerTweakData::applications)
    ).apply(instance, SpawnerTweakData::new));

    public SpawnerTweakData {
        applications = Collections.unmodifiableMap(new LinkedHashMap<>(applications));
    }

    public int countOf(ResourceLocation modifierId) {
        return applications.getOrDefault(modifierId, 0);
    }

    public boolean isEmpty() {
        return applications.isEmpty();
    }

    public SpawnerTweakData withIncrement(ResourceLocation modifierId) {
        Map<ResourceLocation, Integer> copy = new LinkedHashMap<>(applications);
        copy.merge(modifierId, 1, Integer::sum);
        return new SpawnerTweakData(copy);
    }
}
