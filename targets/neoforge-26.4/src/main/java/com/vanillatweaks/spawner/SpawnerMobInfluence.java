package com.vanillatweaks.spawner;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Legacy mob metadata retained for existing worlds; no gameplay effects are applied. */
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
