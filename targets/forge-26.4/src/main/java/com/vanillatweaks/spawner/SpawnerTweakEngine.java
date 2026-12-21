package com.vanillatweaks.spawner;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.InclusiveRange;
import net.minecraft.util.random.WeightedList;
import net.minecraft.util.random.Weighted;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Pure computation layer for Spawner Tweaks. Turns a {@link SpawnerTweakData} record into the
 * exact NBT vanilla's {@link BaseSpawner} already understands (MinSpawnDelay, MaxSpawnDelay,
 * SpawnCount, MaxNearbyEntities, RequiredPlayerRange, SpawnRange) and into the official
 * per-spawner {@code custom_spawn_rules} light override on {@link SpawnData}. No private
 * field access and no Mixin are needed: every value below is read and written through the
 * public {@link BaseSpawner#save(CompoundTag)} / {@link BaseSpawner#load} API and the public
 * SpawnData codec, which is the same mechanism vanilla structures and datapacks use to
 * configure a spawner.
 */
public final class SpawnerTweakEngine {
    private static final InclusiveRange<Integer> FULL_LIGHT_RANGE = new InclusiveRange<>(0, 15);
    private static final Map<String, List<String>> VANILLA_VARIANTS = Map.of(
            "minecraft:zombie", List.of("minecraft:husk", "minecraft:drowned"),
            "minecraft:husk", List.of("minecraft:zombie", "minecraft:drowned"),
            "minecraft:drowned", List.of("minecraft:zombie", "minecraft:husk"),
            "minecraft:skeleton", List.of("minecraft:stray", "minecraft:bogged"),
            "minecraft:stray", List.of("minecraft:skeleton", "minecraft:bogged"),
            "minecraft:bogged", List.of("minecraft:skeleton", "minecraft:stray")
    );

    private SpawnerTweakEngine() {}
    public static CompoundTag saveSpawner(BaseSpawner spawner, Level level) {
        var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess());
        spawner.save(output);
        return output.buildResult();
    }

    private static SpawnerStatDraft computeDraft(SpawnerTweakData data) {
        SpawnerStatDraft draft = new SpawnerStatDraft();
        for (SpawnerTweakModifier modifier : SpawnerTweakModifiers.ALL) {
            int count = data.countOf(modifier.id());
            if (count > 0) {
                modifier.effect().accept(draft, count);
            }
        }
        draft.finish();
        return draft;
    }

    /**
     * Recomputes the effective spawner stats from {@code data} and writes them into the
     * spawner's own persisted NBT, then notifies the level so clients see the (purely
     * cosmetic) spin-speed change. This is the only place that mutates a live spawner.
     */
    public static void applyToBlockEntity(SpawnerBlockEntity blockEntity, Level level, SpawnerTweakData data) {
        applyToBlockEntity(blockEntity, level, SpawnerTweakData.EMPTY, data);
    }

    public static void applyToBlockEntity(SpawnerBlockEntity blockEntity, Level level,
            SpawnerTweakData previousData, SpawnerTweakData data) {
        SpawnerStatDraft previousDraft = computeDraft(previousData);
        SpawnerStatDraft draft = computeDraft(data);
        BaseSpawner spawner = blockEntity.getSpawner();
        CompoundTag tag = saveSpawner(spawner, level);

        tag.putShort("MinSpawnDelay", (short) draft.minSpawnDelay);
        tag.putShort("MaxSpawnDelay", (short) draft.maxSpawnDelay);
        tag.putShort("SpawnCount", (short) draft.spawnCount);
        tag.putShort("MaxNearbyEntities", (short) draft.maxNearbyEntities);
        tag.putShort("RequiredPlayerRange", (short) draft.requiredPlayerRange);
        tag.putShort("SpawnRange", (short) draft.spawnRange);
        short currentDelay = tag.getShortOr("Delay", (short)0);
        if (currentDelay > 0) {
            tag.putShort("Delay", (short) Math.min(currentDelay, draft.maxSpawnDelay));
        }

        applyLightAndVariantRules(tag, draft.blockLightLimit, previousDraft.variantWeightBonusPercent,
                draft.variantWeightBonusPercent, draft.variantsUnlocked);

        spawner.load(level, blockEntity.getBlockPos(), net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
        blockEntity.setChanged();
        var state = level.getBlockState(blockEntity.getBlockPos());
        level.sendBlockUpdated(blockEntity.getBlockPos(), state, state, 3);
    }

    /**
     * Applies the Soul Lantern light override, unlocks vanilla variants with a Nether Star and
     * applies the Dragon's Breath weight bonus using only the public SpawnData codec
     * and {@link WeightedList}. A spawner's {@code SpawnPotentials} list is the exact
     * mechanism vanilla itself uses to make a spawner choose between several possible entities; the
     * first entry is treated as the "primary" spawn and its weight is never overtaken, so the
     * original mob always stays the most common outcome.
     */
    private static void applyLightAndVariantRules(CompoundTag tag, int blockLightLimit,
            double previousVariantBonusPercent, double variantWeightBonusPercent, boolean variantsUnlocked) {
        Optional<SpawnData.CustomSpawnRules> customRules = blockLightLimit < 0
                ? Optional.empty()
                : Optional.of(new SpawnData.CustomSpawnRules(new InclusiveRange<>(0, blockLightLimit), FULL_LIGHT_RANGE));

        if (tag.getCompound("SpawnData").isPresent()) {
            tag.put("SpawnData", withLightRule(tag.getCompoundOrEmpty("SpawnData"), customRules));
        }
        WeightedList<SpawnData> potentials = SpawnData.LIST_CODEC
                .parse(NbtOps.INSTANCE, tag.getListOrEmpty("SpawnPotentials"))
                .result().orElse(WeightedList.of());
        List<Weighted<SpawnData>> entries = new ArrayList<>(potentials.unwrap());
        if (entries.isEmpty() && tag.getCompound("SpawnData").isPresent()) {
            SpawnData primary = SpawnData.CODEC.parse(NbtOps.INSTANCE, tag.getCompoundOrEmpty("SpawnData"))
                    .result().orElseGet(SpawnData::new);
            WeightedList.Builder<SpawnData> fallback = WeightedList.builder();
            fallback.add(primary, 1);
            entries = new ArrayList<>(fallback.build().unwrap());
        }
        if (entries.isEmpty()) return;

        List<SpawnData> spawnData = new ArrayList<>();
        List<Integer> baseWeights = new ArrayList<>();
        for (Weighted<SpawnData> entry : entries) {
            SpawnData original = entry.value();
            spawnData.add(original);
            int currentWeight = entry.weight();
            int baseWeight = spawnData.size() == 1 ? currentWeight
                    : (int) Math.round(currentWeight / (1.0 + previousVariantBonusPercent));
            baseWeights.add(Math.max(1, baseWeight));
        }

        int primaryWeight = Math.max(1, baseWeights.get(0));
        if (primaryWeight < 10) {
            int scale = (int) Math.ceil(10.0 / primaryWeight);
            for (int i = 0; i < baseWeights.size(); i++) baseWeights.set(i, baseWeights.get(i) * scale);
            primaryWeight = baseWeights.get(0);
        }

        if (variantsUnlocked) {
            unlockVanillaVariants(spawnData, baseWeights, primaryWeight);
        }

        WeightedList.Builder<SpawnData> builder = WeightedList.builder();
        for (int i = 0; i < spawnData.size(); i++) {
            SpawnData original = spawnData.get(i);
            int baseWeight = Math.max(1, baseWeights.get(i));
            int weight = i == 0 ? primaryWeight
                    : Math.min((int) Math.round(baseWeight * (1.0 + variantWeightBonusPercent)), primaryWeight - 1);
            builder.add(new SpawnData(original.getEntityToSpawn(), customRules, original.getEquipment()), Math.max(1, weight));
        }
        tag.put("SpawnPotentials", SpawnData.LIST_CODEC.encodeStart(NbtOps.INSTANCE, builder.build()).getOrThrow());
    }

    private static void unlockVanillaVariants(List<SpawnData> spawnData, List<Integer> baseWeights, int primaryWeight) {
        String primaryId = spawnData.get(0).getEntityToSpawn().getStringOr("id", "");
        List<String> variants = VANILLA_VARIANTS.getOrDefault(primaryId, List.of());
        if (variants.isEmpty()) return;

        Set<String> existing = new HashSet<>();
        for (SpawnData entry : spawnData) existing.add(entry.getEntityToSpawn().getStringOr("id", ""));
        int variantWeight = Math.max(1, (int) Math.round(primaryWeight * ServerConfig.SPAWNER_VARIANT_BASE_WEIGHT_PERCENT.get()));
        variantWeight = Math.min(variantWeight, primaryWeight - 1);

        for (String variantId : variants) {
            if (!existing.add(variantId)) continue;
            CompoundTag entityTag = new CompoundTag();
            entityTag.putString("id", variantId);
            spawnData.add(new SpawnData(entityTag, Optional.empty(), Optional.empty()));
            baseWeights.add(variantWeight);
        }
    }

    private static CompoundTag withLightRule(CompoundTag spawnDataTag, Optional<SpawnData.CustomSpawnRules> customRules) {
        SpawnData original = SpawnData.CODEC.parse(NbtOps.INSTANCE, spawnDataTag).result().orElseGet(SpawnData::new);
        SpawnData updated = new SpawnData(original.getEntityToSpawn(), customRules, original.getEquipment());
        return (CompoundTag) SpawnData.CODEC.encodeStart(NbtOps.INSTANCE, updated).getOrThrow();
    }

    /** Chance [0,1) that this Spawner's own spawn-cycle sound cue should be muted this cycle (Wool). */
    public static double woolSoundMuteChance(SpawnerTweakData data) {
        return computeDraft(data).soundMuteChance;
    }

    /** Percentage of a freshly spawned mob's starting max health that Pointed Dripstone should shave off. */
    public static double dripstoneHealthReductionPercent(SpawnerTweakData data) {
        return computeDraft(data).healthReductionPercent;
    }

    /** Bundles the per-spawn, per-death effects (drops, experience, equipment) into one immutable snapshot. */
    public static SpawnerMobInfluence computeMobInfluence(SpawnerTweakData data) {
        SpawnerStatDraft draft = computeDraft(data);
        return new SpawnerMobInfluence(draft.dropBonusPercent, draft.xpBonusPercent, draft.equipmentEnchantBonusPercent);
    }

    /**
     * Returns whether one more application changes an effective value. There is deliberately
     * no shared capacity and no arbitrary stack count: each material remains applicable until
     * its own configured floor or ceiling is saturated.
     */
    public static boolean canApply(SpawnerTweakData data, SpawnerTweakModifier modifier) {
        SpawnerStatDraft before = computeDraft(data);
        SpawnerStatDraft after = computeDraft(data.withIncrement(modifier.id()));
        return !before.sameEffectiveStats(after);
    }

    /** Vanilla-friendly summary lines: one line per effective attribute actually changed. */
    public static List<Component> buildSummary(SpawnerTweakData data) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.literal("=-=-=-=-=-[ ")
                .append(Component.translatable("spawner_tweaks.title"))
                .append(Component.literal(" ]-=-=-=-=-="))
                .withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.BOLD));

        if (data.isEmpty()) {
            lines.add(Component.literal("|-- ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(Component.translatable("spawner_tweaks.message.no_modifiers")
                            .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC)));
            lines.add(summaryFooter());
            return lines;
        }

        SpawnerStatDraft draft = computeDraft(data);
        List<Component> cycle = new ArrayList<>();
        if (draft.minSpawnDelay != 200) {
            cycle.add(Component.translatable("spawner_tweaks.attribute.min_delay", draft.minSpawnDelay));
        }
        if (draft.maxSpawnDelay != 800) {
            cycle.add(Component.translatable("spawner_tweaks.attribute.max_delay", draft.maxSpawnDelay));
        }
        if (draft.spawnCount != 4) {
            cycle.add(Component.translatable("spawner_tweaks.attribute.spawn_count", draft.spawnCount));
        }
        if (draft.maxNearbyEntities != 6) {
            cycle.add(Component.translatable("spawner_tweaks.attribute.nearby_limit", draft.maxNearbyEntities));
        }
        addSummarySection(lines, "spawner_tweaks.group.cycle", ChatFormatting.GOLD, cycle);

        List<Component> operation = new ArrayList<>();
        if (draft.requiredPlayerRange != 16) {
            operation.add(Component.translatable("spawner_tweaks.attribute.activation_range", draft.requiredPlayerRange));
        }
        if (draft.spawnRange != 4) {
            operation.add(Component.translatable("spawner_tweaks.attribute.spawn_range", draft.spawnRange));
        }
        if (draft.blockLightLimit >= 0) {
            operation.add(Component.translatable("spawner_tweaks.attribute.light_tolerance", draft.blockLightLimit));
        }
        if (draft.soundMuteChance > 0) {
            operation.add(Component.translatable("spawner_tweaks.attribute.wool", percentString(draft.soundMuteChance)));
        }
        addSummarySection(lines, "spawner_tweaks.group.operation", ChatFormatting.AQUA, operation);

        List<Component> rewards = new ArrayList<>();
        if (draft.dropBonusPercent > 0) {
            rewards.add(Component.translatable("spawner_tweaks.attribute.emerald_block", "+" + percentString(draft.dropBonusPercent)));
        }
        if (draft.xpBonusPercent > 0) {
            rewards.add(Component.translatable("spawner_tweaks.attribute.lapis_block", "+" + percentString(draft.xpBonusPercent)));
        }
        if (draft.equipmentEnchantBonusPercent > 0) {
            rewards.add(Component.translatable("spawner_tweaks.attribute.amethyst_shard", "+" + percentString(draft.equipmentEnchantBonusPercent)));
        }
        addSummarySection(lines, "spawner_tweaks.group.rewards", ChatFormatting.GREEN, rewards);

        List<Component> mobs = new ArrayList<>();
        if (draft.healthReductionPercent > 0) {
            mobs.add(Component.translatable("spawner_tweaks.attribute.pointed_dripstone", percentString(draft.healthReductionPercent)));
        }
        addSummarySection(lines, "spawner_tweaks.group.mobs", ChatFormatting.RED, mobs);

        List<Component> variants = new ArrayList<>();
        if (draft.variantsUnlocked) {
            variants.add(Component.translatable("spawner_tweaks.attribute.nether_star"));
        }
        if (draft.variantWeightBonusPercent > 0) {
            variants.add(Component.translatable("spawner_tweaks.attribute.dragon_breath", "+" + percentString(draft.variantWeightBonusPercent)));
        }
        addSummarySection(lines, "spawner_tweaks.group.variants", ChatFormatting.LIGHT_PURPLE, variants);
        lines.add(summaryFooter());
        return lines;
    }

    private static void addSummarySection(List<Component> lines, String titleKey, ChatFormatting color,
            List<Component> attributes) {
        if (attributes.isEmpty()) return;
        lines.add(Component.literal("|--[ ").withStyle(ChatFormatting.DARK_GRAY)
                .append(Component.translatable(titleKey).withStyle(color, ChatFormatting.BOLD))
                .append(Component.literal(" ]").withStyle(ChatFormatting.DARK_GRAY)));
        for (Component attribute : attributes) {
            lines.add(Component.literal("|   ").withStyle(ChatFormatting.DARK_GRAY)
                    .append(attribute.copy().withStyle(color)));
        }
    }

    private static Component summaryFooter() {
        return Component.literal("\\_________________________________/" )
                .withStyle(ChatFormatting.DARK_AQUA);
    }

    private static String percentString(double fraction) {
        return Math.round(fraction * 100) + "%";
    }
}
