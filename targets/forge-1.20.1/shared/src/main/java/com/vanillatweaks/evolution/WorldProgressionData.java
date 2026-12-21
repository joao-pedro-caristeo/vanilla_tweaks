package com.vanillatweaks.evolution;

import net.minecraft.core.HolderLookup;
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

    private final EnumSet<EvolutionMilestone> milestones = EnumSet.noneOf(EvolutionMilestone.class);
    private final Map<Long, Integer> monumentElderGuardians = new HashMap<>();
    private double manualAdjustment;
    private double manualOverride = -1.0;
    private double worldProgression;

    public static WorldProgressionData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(WorldProgressionData::load,WorldProgressionData::new,FILE_ID);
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
        double clamped = net.minecraft.util.Mth.clamp(value, 0.0, 1.0);
        if (Math.abs(worldProgression - clamped) < 0.0000001) return;
        worldProgression = clamped;
        setDirty();
    }

    public void setManualOverride(double value) {
        manualOverride = net.minecraft.util.Mth.clamp(value, 0.0, 1.0);
        setDirty();
    }

    public void addManualAdjustment(double value) {
        manualOverride = -1.0;
        manualAdjustment = net.minecraft.util.Mth.clamp(manualAdjustment + value, -1.0, 1.0);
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

    @Override
    public CompoundTag save(CompoundTag tag) {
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

    static WorldProgressionData load(CompoundTag tag) {
        WorldProgressionData data = new WorldProgressionData();
        for (EvolutionMilestone milestone : EvolutionMilestone.values()) {
            if (tag.getBoolean("milestone_" + milestone.name().toLowerCase(Locale.ROOT))) data.milestones.add(milestone);
        }
        CompoundTag monuments = tag.getCompound("monument_elder_guardians_by_structure");
        for (String key : monuments.getAllKeys()) {
            try {
                data.monumentElderGuardians.put(Long.parseLong(key), net.minecraft.util.Mth.clamp(monuments.getInt(key), 0, 3));
            } catch (NumberFormatException ignored) {
                // Invalid external NBT is ignored without preventing the rest of the world data from loading.
            }
        }
        int legacyGuardians = net.minecraft.util.Mth.clamp(tag.getInt("monument_elder_guardians"), 0, 3);
        if (legacyGuardians > 0 && data.monumentElderGuardians.isEmpty()) data.monumentElderGuardians.put(0L, legacyGuardians);
        data.manualAdjustment = net.minecraft.util.Mth.clamp(tag.getDouble("manual_adjustment"), -1.0, 1.0);
        data.manualOverride = tag.contains("manual_override") ? net.minecraft.util.Mth.clamp(tag.getDouble("manual_override"), -1.0, 1.0) : -1.0;
        data.worldProgression = net.minecraft.util.Mth.clamp(tag.getDouble("world_progression"), 0.0, 1.0);
        return data;
    }
}
