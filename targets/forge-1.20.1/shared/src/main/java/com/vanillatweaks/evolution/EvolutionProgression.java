package com.vanillatweaks.evolution;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.server.MinecraftServer;

public final class EvolutionProgression {
    public static Snapshot snapshot(MinecraftServer server) {
        WorldProgressionData data = WorldProgressionData.get(server);
        long days = Math.max(0L, server.overworld().getDayTime() / 24000L);
        long completedDays = (days / 5L) * 5L;
        double time = Math.min(completedDays / (double) ServerConfig.EVOLUTION_MAX_TIME_DAYS.get(), 1.0)
                * ServerConfig.EVOLUTION_TIME_MAX.get();
        double dimensions = value(data, EvolutionMilestone.NETHER, ServerConfig.EVOLUTION_NETHER.get())
                + value(data, EvolutionMilestone.END, ServerConfig.EVOLUTION_END.get());
        double bosses = value(data, EvolutionMilestone.WITHER, ServerConfig.EVOLUTION_WITHER.get())
                + value(data, EvolutionMilestone.ENDER_DRAGON, ServerConfig.EVOLUTION_DRAGON.get());
        double landmarks = value(data, EvolutionMilestone.ANCIENT_CITY, ServerConfig.EVOLUTION_ANCIENT_CITY.get())
                + value(data, EvolutionMilestone.MAXIMUM_RAID, ServerConfig.EVOLUTION_MAX_RAID.get())
                + value(data, EvolutionMilestone.OCEAN_MONUMENT, ServerConfig.EVOLUTION_MONUMENT.get())
                + value(data, EvolutionMilestone.WOODLAND_MANSION, ServerConfig.EVOLUTION_MANSION.get())
               ;
        double available = ServerConfig.EVOLUTION_ANCIENT_CITY.get()+ServerConfig.EVOLUTION_MAX_RAID.get()+ServerConfig.EVOLUTION_MONUMENT.get()+ServerConfig.EVOLUTION_MANSION.get();
        if(available>0)landmarks*=1+ServerConfig.EVOLUTION_TRIAL_CHAMBER.get()/available;
        double calculated = net.minecraft.util.Mth.clamp(time + dimensions + bosses + landmarks + data.manualAdjustment(), 0.0, 1.0);
        double total = data.manualOverride() >= 0.0 ? data.manualOverride() : calculated;
        total = net.minecraft.util.Mth.clamp(total, 0.0, 1.0);
        data.updateWorldProgression(total);
        return new Snapshot(days, time, dimensions, bosses, landmarks, total);
    }

    private static double value(WorldProgressionData data, EvolutionMilestone milestone, double configured) {
        return data.has(milestone) ? configured : 0.0;
    }

    public record Snapshot(long worldDays, double time, double dimensions, double bosses, double landmarks, double total) {}

    private EvolutionProgression() {}
}
