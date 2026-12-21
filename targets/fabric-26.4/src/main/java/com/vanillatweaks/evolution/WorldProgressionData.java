package com.vanillatweaks.evolution;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.minecraft.util.datafix.DataFixTypes;
import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.EnumSet;
import java.util.Locale;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

/** Global evolution state stored once in the overworld's data storage. */
public final class WorldProgressionData extends SavedData {
    public static final String FILE_ID = "vanillatweaks_world_progression";
    private static final Codec<WorldProgressionData> CODEC = CompoundTag.CODEC.xmap(
            tag -> load(tag, null), data -> data.save(new CompoundTag(), null));
    private static final SavedDataType<WorldProgressionData> TYPE = new SavedDataType<>(
            Identifier.withDefaultNamespace(FILE_ID), WorldProgressionData::new, CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    private final EnumSet<EvolutionMilestone> milestones = EnumSet.noneOf(EvolutionMilestone.class);
    private final Map<Long, Integer> monumentElderGuardians = new HashMap<>();
    private double manualAdjustment;
    private double manualOverride = -1.0;
    private double worldProgression;

    public static WorldProgressionData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public boolean has(EvolutionMilestone milestone) {
        return milestones.contains(milestone);
    }

    public Set<EvolutionMilestone> milestones() {
        return Set.copyOf(milestones);
    }

    public boolean complete(EvolutionMilestone milestone) {
        if (!milestones.add(milestone)) return false;
        setDirty();
        return true;
    }

    public int monumentElderGuardians() {
        return monumentElderGuardians.values().stream().mapToInt(Integer::intValue).max().orElse(0);
    }

    public boolean recordMonumentElderGuardian() {
        return recordMonumentElderGuardian(0L);
    }

    public boolean recordMonumentElderGuardian(long monumentId) {
        if (has(EvolutionMilestone.OCEAN_MONUMENT)) return false;
        int defeated = Math.min(3, monumentElderGuardians.getOrDefault(monumentId, 0) + 1);
        monumentElderGuardians.put(monumentId, defeated);
        if (defeated >= 3) milestones.add(EvolutionMilestone.OCEAN_MONUMENT);
        setDirty();
        return defeated >= 3;
    }

    public double manualAdjustment() {
        return manualAdjustment;
    }

    public double manualOverride() {
        return manualOverride;
    }

    public double worldProgression() {
        return worldProgression;
    }

    public void updateWorldProgression(double value) {
        double clamped = Math.clamp(value, 0.0, 1.0);
        if (Math.abs(worldProgression - clamped) < 0.0000001) return;
        worldProgression = clamped;
        setDirty();
    }

    public void setManualOverride(double value) {
        manualOverride = Math.clamp(value, 0.0, 1.0);
        setDirty();
    }

    public void addManualAdjustment(double value) {
        manualOverride = -1.0;
        manualAdjustment = Math.clamp(manualAdjustment + value, -1.0, 1.0);
        setDirty();
    }

    public void reset() {
        milestones.clear();
        monumentElderGuardians.clear();
        manualAdjustment = 0.0;
        manualOverride = -1.0;
        worldProgression = 0.0;
        setDirty();
    }

    public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
        for (EvolutionMilestone milestone : EvolutionMilestone.values()) {
            tag.putBoolean("milestone_" + milestone.name().toLowerCase(Locale.ROOT), has(milestone));
        }
        CompoundTag monuments = new CompoundTag();
        monumentElderGuardians.forEach((id, count) -> monuments.putInt(Long.toString(id), count));
        tag.put("monument_elder_guardians_by_structure", monuments);
        tag.putDouble("manual_adjustment", manualAdjustment);
        tag.putDouble("manual_override", manualOverride);
        tag.putDouble("world_progression", worldProgression);
        return tag;
    }

    static WorldProgressionData load(CompoundTag tag, HolderLookup.Provider registries) {
        WorldProgressionData data = new WorldProgressionData();
        for (EvolutionMilestone milestone : EvolutionMilestone.values()) {
            if (tag.getBooleanOr("milestone_" + milestone.name().toLowerCase(Locale.ROOT), false)) data.milestones.add(milestone);
        }
        CompoundTag monuments = tag.getCompoundOrEmpty("monument_elder_guardians_by_structure");
        for (String key : monuments.keySet()) {
            try {
                data.monumentElderGuardians.put(Long.parseLong(key), Math.clamp(monuments.getIntOr(key, 0), 0, 3));
            } catch (NumberFormatException ignored) {
                // Invalid external NBT is ignored without preventing the rest of the world data from loading.
            }
        }
        int legacyGuardians = Math.clamp(tag.getIntOr("monument_elder_guardians", 0), 0, 3);
        if (legacyGuardians > 0 && data.monumentElderGuardians.isEmpty()) data.monumentElderGuardians.put(0L, legacyGuardians);
        data.manualAdjustment = Math.clamp(tag.getDoubleOr("manual_adjustment", 0.0), -1.0, 1.0);
        data.manualOverride = tag.contains("manual_override") ? Math.clamp(tag.getDoubleOr("manual_override", -1.0), -1.0, 1.0) : -1.0;
        data.worldProgression = Math.clamp(tag.getDoubleOr("world_progression", 0.0), 0.0, 1.0);
        return data;
    }
}
