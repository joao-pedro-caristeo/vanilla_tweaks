package com.vanillatweaks.evolution;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.ElderGuardian;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BuiltinStructures;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AdvancementEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class EvolutionMilestoneHandler {
    private static final String TRIAL_VAULT_ADVANCEMENT = "minecraft:adventure/under_lock_and_key";

    @SubscribeEvent
    public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        recordCurrentDimension(player, event.getTo());
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) recordCurrentDimension(player, player.level().dimension());
    }

    private static void recordCurrentDimension(ServerPlayer player, net.minecraft.resources.ResourceKey<Level> dimension) {
        if (dimension == Level.NETHER) complete(player.server, EvolutionMilestone.NETHER);
        else if (dimension == Level.END) complete(player.server, EvolutionMilestone.END);
    }

    @SubscribeEvent
    public static void onBossOrGuardianDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (event.getEntity() instanceof WitherBoss) {
            complete(level.getServer(), EvolutionMilestone.WITHER);
        } else if (event.getEntity() instanceof EnderDragon) {
            complete(level.getServer(), EvolutionMilestone.ENDER_DRAGON);
        } else if (event.getEntity() instanceof ElderGuardian) {
            StructureStart monument = structureAt(level, event.getEntity().blockPosition(), BuiltinStructures.OCEAN_MONUMENT);
            if (!monument.isValid()) return;
            WorldProgressionData data = WorldProgressionData.get(level.getServer());
            boolean completedBefore = data.has(EvolutionMilestone.OCEAN_MONUMENT);
            if (data.recordMonumentElderGuardian(monument.getChunkPos().toLong()) && !completedBefore) milestoneChanged(level.getServer());
        }
    }

    @SubscribeEvent
    public static void onRaidVictory(MobEffectEvent.Added event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getEffectInstance() == null) return;
        if (event.getEffectInstance().is(MobEffects.HERO_OF_THE_VILLAGE)
                && event.getEffectInstance().getAmplifier() >= 4) {
            complete(player.server, EvolutionMilestone.MAXIMUM_RAID);
        }
    }

    @SubscribeEvent
    public static void onAdvancement(AdvancementEvent.AdvancementEarnEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        AdvancementHolder advancement = event.getAdvancement();
        if (advancement.id().toString().equals(TRIAL_VAULT_ADVANCEMENT)) {
            complete(player.server, EvolutionMilestone.TRIAL_CHAMBER);
        }
    }

    @SubscribeEvent
    public static void inspectStructures(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 0
                || !ServerConfig.WORLD_EVOLUTION.get()) return;
        ServerLevel level = player.serverLevel();
        WorldProgressionData data = WorldProgressionData.get(player.server);
        if (!data.has(EvolutionMilestone.ANCIENT_CITY)
                && inside(level, player.blockPosition(), BuiltinStructures.ANCIENT_CITY)) {
            complete(player.server, EvolutionMilestone.ANCIENT_CITY);
        }
        if (!data.has(EvolutionMilestone.WOODLAND_MANSION)
                && inside(level, player.blockPosition(), BuiltinStructures.WOODLAND_MANSION)) {
            complete(player.server, EvolutionMilestone.WOODLAND_MANSION);
        }
    }

    private static boolean inside(ServerLevel level, net.minecraft.core.BlockPos pos,
                                  net.minecraft.resources.ResourceKey<Structure> key) {
        return structureAt(level, pos, key).isValid();
    }

    private static StructureStart structureAt(ServerLevel level, net.minecraft.core.BlockPos pos,
                                              net.minecraft.resources.ResourceKey<Structure> key) {
        Structure structure = level.registryAccess().registryOrThrow(Registries.STRUCTURE).get(key);
        return structure == null ? StructureStart.INVALID_START : level.structureManager().getStructureWithPieceAt(pos, structure);
    }

    public static boolean complete(MinecraftServer server, EvolutionMilestone milestone) {
        if (!ServerConfig.WORLD_EVOLUTION.get() || !WorldProgressionData.get(server).complete(milestone)) return false;
        milestoneChanged(server);
        return true;
    }

    public static void changed(MinecraftServer server) {
        EvolutionMobScaling.requestRefresh(server);
    }

    private static void milestoneChanged(MinecraftServer server) {
        changed(server);
        if (ServerConfig.EVOLUTION_MILESTONE_MESSAGE.get()) {
            server.getPlayerList().broadcastSystemMessage(
                    Component.translatable("message.vanillatweaks.world_more_hostile"), false);
        }
    }

    /** Rebuilds only facts that can be recovered without inventing historical kills or discoveries. */
    public static void recalculateRecoverable(MinecraftServer server) {
        WorldProgressionData data = WorldProgressionData.get(server);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level().dimension() == Level.NETHER) data.complete(EvolutionMilestone.NETHER);
            else if (player.level().dimension() == Level.END) data.complete(EvolutionMilestone.END);
        }
        if (server.getLevel(Level.END) != null && server.getLevel(Level.END).getDragonFight() != null
                && server.getLevel(Level.END).getDragonFight().hasPreviouslyKilledDragon()) {
            data.complete(EvolutionMilestone.ENDER_DRAGON);
        }
        EvolutionMobScaling.requestRefresh(server);
    }

    private EvolutionMilestoneHandler() {}
}
