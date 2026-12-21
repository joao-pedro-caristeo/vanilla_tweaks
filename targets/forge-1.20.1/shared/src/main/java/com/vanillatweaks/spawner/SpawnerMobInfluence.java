package com.vanillatweaks.spawner;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Immutable snapshot of the Spawner Tweak bonuses a single mob was born with, taken once at
 * spawn time from its origin Spawner (Emerald Block, Lapis Lazuli Block, Amethyst Shard).
 * Persisted as a NeoForge data attachment directly on the entity, so it survives chunk
 * unload/reload exactly like any other entity data, and is read again on death/loot/equip.
 */
public record SpawnerMobInfluence(double dropBonusPercent, double xpBonusPercent, double equipmentEnchantBonusPercent) {
    public static final SpawnerMobInfluence NONE = new SpawnerMobInfluence(0, 0, 0);

    public static final Codec<SpawnerMobInfluence> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("drop_bonus_percent").forGetter(SpawnerMobInfluence::dropBonusPercent),
            Codec.DOUBLE.fieldOf("xp_bonus_percent").forGetter(SpawnerMobInfluence::xpBonusPercent),
            Codec.DOUBLE.fieldOf("equipment_enchant_bonus_percent").forGetter(SpawnerMobInfluence::equipmentEnchantBonusPercent)
    ).apply(instance, SpawnerMobInfluence::new));

    public boolean isNone() {
        return dropBonusPercent <= 0 && xpBonusPercent <= 0 && equipmentEnchantBonusPercent <= 0;
    }
}
