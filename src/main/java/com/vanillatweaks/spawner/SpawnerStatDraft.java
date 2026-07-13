package com.vanillatweaks.spawner;

import com.vanillatweaks.config.ServerConfig;

/**
 * Mutable working copy of the vanilla BaseSpawner numeric fields plus the extra per-spawner
 * rules Spawner Tweaks controls (light tolerance, no-player operation). Every modifier writes
 * into this draft; {@link SpawnerTweakEngine} then clamps it once at the end and turns it into
 * the NBT tags BaseSpawner already understands.
 *
 * All values start at the vanilla BaseSpawner defaults so a Spawner with no Tweaks applied is
 * byte-for-byte identical to an untouched vanilla spawner.
 */
final class SpawnerStatDraft {
    int minSpawnDelay = 200;
    int maxSpawnDelay = 800;
    int spawnCount = 4;
    int maxNearbyEntities = 6;
    int requiredPlayerRange = 16;
    int spawnRange = 4;
    /** -1 means "no custom light rule": the mob's own vanilla spawn-placement light rule applies. */
    int blockLightLimit = -1;
    /** Chance [0,1) that the Spawner's own spawn-cycle sound cue is muted this cycle. */
    double soundMuteChance = 0.0;
    /** Extra chance [0,1) per dropped item stack to duplicate one unit. */
    double dropBonusPercent = 0.0;
    /** Extra experience percentage on death. */
    double xpBonusPercent = 0.0;
    /** Extra chance [0,1) to enchant a piece of equipment the mob already spawned with. */
    double equipmentEnchantBonusPercent = 0.0;
    /** Percentage shaved off the spawned mob's starting max health. */
    double healthReductionPercent = 0.0;
    /** Extra relative weight given to non-primary SpawnPotentials entries. */
    double variantWeightBonusPercent = 0.0;
    /** Whether a Nether Star has unlocked the primary mob's vanilla variants. */
    boolean variantsUnlocked = false;

    void applySugar(int count) {
        minSpawnDelay = 200 - ServerConfig.SPAWNER_SUGAR_STEP_TICKS.get() * count;
    }

    void applyClock(int count) {
        maxSpawnDelay = 800 - ServerConfig.SPAWNER_CLOCK_STEP_TICKS.get() * count;
    }

    void applySpawnCount(int count) {
        spawnCount = Math.min(ServerConfig.SPAWNER_SPAWN_COUNT_MAX.get(), 4 + ServerConfig.SPAWNER_SPAWN_COUNT_STEP.get() * count);
    }

    void applyNearbyLimit(int count) {
        maxNearbyEntities = Math.min(ServerConfig.SPAWNER_NEARBY_LIMIT_MAX.get(), 6 + ServerConfig.SPAWNER_NEARBY_LIMIT_STEP.get() * count);
    }

    void applyActivationRange(int count) {
        requiredPlayerRange = Math.max(requiredPlayerRange,
                Math.min(ServerConfig.SPAWNER_ACTIVATION_RANGE_MAX.get(), 16 + ServerConfig.SPAWNER_ACTIVATION_RANGE_STEP.get() * count));
    }

    void applySpawnRange(int count) {
        spawnRange = Math.min(ServerConfig.SPAWNER_SPAWN_RANGE_MAX.get(), 4 + ServerConfig.SPAWNER_SPAWN_RANGE_STEP.get() * count);
    }

    void applyLightTolerance(int count) {
        int current = Math.max(0, blockLightLimit);
        blockLightLimit = Math.min(ServerConfig.SPAWNER_LIGHT_TOLERANCE_MAX.get(),
                current + ServerConfig.SPAWNER_LIGHT_TOLERANCE_STEP.get() * count);
    }

    void applyWool(int count) {
        soundMuteChance = Math.min(ServerConfig.SPAWNER_WOOL_SOUND_MAX_PERCENT.get(), ServerConfig.SPAWNER_WOOL_SOUND_STEP_PERCENT.get() * count);
    }

    void applyEmeraldDrops(int count) {
        dropBonusPercent = Math.min(ServerConfig.SPAWNER_EMERALD_DROP_MAX_PERCENT.get(), ServerConfig.SPAWNER_EMERALD_DROP_STEP_PERCENT.get() * count);
    }

    void applyLapisXp(int count) {
        xpBonusPercent = Math.min(ServerConfig.SPAWNER_LAPIS_XP_MAX_PERCENT.get(), ServerConfig.SPAWNER_LAPIS_XP_STEP_PERCENT.get() * count);
    }

    void applyAmethystEquipment(int count) {
        equipmentEnchantBonusPercent = Math.min(ServerConfig.SPAWNER_AMETHYST_EQUIPMENT_MAX_PERCENT.get(), ServerConfig.SPAWNER_AMETHYST_EQUIPMENT_STEP_PERCENT.get() * count);
    }

    void applyDripstoneHealth(int count) {
        healthReductionPercent = Math.min(ServerConfig.SPAWNER_DRIPSTONE_HEALTH_MAX_PERCENT.get(), ServerConfig.SPAWNER_DRIPSTONE_HEALTH_STEP_PERCENT.get() * count);
    }

    void applyDragonBreathVariant(int count) {
        variantWeightBonusPercent = Math.min(ServerConfig.SPAWNER_DRAGON_BREATH_VARIANT_MAX_PERCENT.get(), ServerConfig.SPAWNER_DRAGON_BREATH_VARIANT_STEP_PERCENT.get() * count);
    }

    void applyNetherStar() {
        variantsUnlocked = true;
    }

    boolean sameEffectiveStats(SpawnerStatDraft other) {
        return minSpawnDelay == other.minSpawnDelay && maxSpawnDelay == other.maxSpawnDelay
                && spawnCount == other.spawnCount && maxNearbyEntities == other.maxNearbyEntities
                && requiredPlayerRange == other.requiredPlayerRange && spawnRange == other.spawnRange
                && blockLightLimit == other.blockLightLimit
                && Double.compare(soundMuteChance, other.soundMuteChance) == 0
                && Double.compare(dropBonusPercent, other.dropBonusPercent) == 0
                && Double.compare(xpBonusPercent, other.xpBonusPercent) == 0
                && Double.compare(equipmentEnchantBonusPercent, other.equipmentEnchantBonusPercent) == 0
                && Double.compare(healthReductionPercent, other.healthReductionPercent) == 0
                && Double.compare(variantWeightBonusPercent, other.variantWeightBonusPercent) == 0
                && variantsUnlocked == other.variantsUnlocked;
    }

    /** Clamps every field to a safe, internally consistent state. Always call this last. */
    void finish() {
        int floor = ServerConfig.SPAWNER_DELAY_FLOOR_TICKS.get();
        int gap = ServerConfig.SPAWNER_DELAY_GAP_TICKS.get();
        minSpawnDelay = Math.max(floor, minSpawnDelay);
        maxSpawnDelay = Math.max(floor, maxSpawnDelay);
        if (maxSpawnDelay < minSpawnDelay + gap) {
            maxSpawnDelay = minSpawnDelay + gap;
        }
        spawnCount = Math.max(1, Math.min(spawnCount, ServerConfig.SPAWNER_SPAWN_COUNT_MAX.get()));
        maxNearbyEntities = Math.max(1, Math.min(maxNearbyEntities, ServerConfig.SPAWNER_NEARBY_LIMIT_MAX.get()));
        requiredPlayerRange = Math.max(1, Math.min(requiredPlayerRange, ServerConfig.SPAWNER_ACTIVATION_RANGE_MAX.get()));
        spawnRange = Math.max(1, Math.min(spawnRange, ServerConfig.SPAWNER_SPAWN_RANGE_MAX.get()));
        blockLightLimit = blockLightLimit < 0 ? -1 : Math.max(0, Math.min(blockLightLimit, ServerConfig.SPAWNER_LIGHT_TOLERANCE_MAX.get()));
        soundMuteChance = Math.max(0.0, Math.min(soundMuteChance, ServerConfig.SPAWNER_WOOL_SOUND_MAX_PERCENT.get()));
        dropBonusPercent = Math.max(0.0, Math.min(dropBonusPercent, ServerConfig.SPAWNER_EMERALD_DROP_MAX_PERCENT.get()));
        xpBonusPercent = Math.max(0.0, Math.min(xpBonusPercent, ServerConfig.SPAWNER_LAPIS_XP_MAX_PERCENT.get()));
        equipmentEnchantBonusPercent = Math.max(0.0, Math.min(equipmentEnchantBonusPercent, ServerConfig.SPAWNER_AMETHYST_EQUIPMENT_MAX_PERCENT.get()));
        // Hard safety floor: even at the configured maximum, a spawned mob always keeps at least 50% of its base health.
        healthReductionPercent = Math.max(0.0, Math.min(healthReductionPercent, Math.min(ServerConfig.SPAWNER_DRIPSTONE_HEALTH_MAX_PERCENT.get(), 0.5)));
        variantWeightBonusPercent = Math.max(0.0, Math.min(variantWeightBonusPercent, ServerConfig.SPAWNER_DRAGON_BREATH_VARIANT_MAX_PERCENT.get()));
    }
}
