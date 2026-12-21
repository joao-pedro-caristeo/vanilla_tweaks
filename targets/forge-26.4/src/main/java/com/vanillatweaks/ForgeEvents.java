package com.vanillatweaks;

import com.vanillatweaks.autotool.*;
import com.vanillatweaks.blocks.*;
import com.vanillatweaks.damage.*;
import com.vanillatweaks.effects.*;
import com.vanillatweaks.enchantment.*;
import com.vanillatweaks.evolution.*;
import com.vanillatweaks.mining.*;
import com.vanillatweaks.mount.*;
import com.vanillatweaks.movement.*;
import com.vanillatweaks.spawner.*;
import com.vanillatweaks.toolmode.*;
import com.vanillatweaks.trim.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.listener.Priority;

final class ForgeEvents {
    static void register() {
        ShieldBlockEvent.BUS.addListener(ShieldEnchantmentHandler::blocked);
        LivingSwapItemsEvent.Hands.BUS.addListener(ToolModeHandler::swap);
        PlayerEvent.BreakSpeed.BUS.addListener(MiningSynergyHandler::onBreakSpeed);
        MobSpawnEvent.FinalizeSpawn.BUS.addListener(SpawnerMobInfluenceHandler::onFinalizeSpawn);
        EntityJoinLevelEvent.BUS.addListener(SpawnerMobInfluenceHandler::onEntityJoin);
        LivingDropsEvent.BUS.addListener(SpawnerMobInfluenceHandler::onLivingDrops);
        LivingExperienceDropEvent.BUS.addListener(SpawnerMobInfluenceHandler::onExperienceDrop);
        PlayerInteractEvent.RightClickBlock.BUS.addListener(SpawnerTweakInteractionHandler::onRightClickSpawner);
        PlayerXpEvent.PickupXp.BUS.addListener(TrimExperienceHandler::xp);
        MobEffectEvent.Applicable.BUS.addListener(TrimPotionHandler::applicable);
        LivingHurtEvent.BUS.addListener(TrimDamageHandler::damage);
        LivingKnockBackEvent.BUS.addListener(TrimDamageHandler::knockback);
        MobEffectEvent.Added.BUS.addListener(TrimEffectHandler::effectAdded);
        LivingEquipmentChangeEvent.BUS.addListener(TrimEffectHandler::equipmentChanged);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(TrimEffectHandler::login);
        PlayerEvent.PlayerRespawnEvent.BUS.addListener(TrimEffectHandler::respawn);
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(TrimEffectHandler::dimension);
        PlayerTickEvent.Post.BUS.addListener(TrimEffectHandler::tick);
        PlayerTickEvent.Post.BUS.addListener(TrimPickupHandler::tick);
        BlockEvent.BreakEvent.BUS.addListener(Priority.LOWEST, TrimFortuneHandler::beforeBreak);
        BlockEvent.BreakEvent.BUS.addListener(Priority.LOWEST, SilkTouchSpawnerHandler::beforeBreak);
        PlayerTickEvent.Post.BUS.addListener(TrimFortuneHandler::safetyRestore);
        BlockEvent.BreakEvent.BUS.addListener(TrimOreDetectionHandler::breakOre);
        ServerTickEvent.Post.BUS.addListener(TrimOreDetectionHandler::cleanup);
        PlayerTickEvent.Post.BUS.addListener(PowderSnowSynergyHandler::onPlayerTick);
        PlayerInteractEvent.LeftClickBlock.BUS.addListener(AutoToolSwapManager::click);
        BlockEvent.BreakEvent.BUS.addListener(AutoToolSwapManager::blockBroken);
        PlayerEvent.PlayerLoggedOutEvent.BUS.addListener(AutoToolSwapManager::logout);
        EntityJoinLevelEvent.BUS.addListener(EvolutionMobScaling::onEntityJoin);
        LivingChangeTargetEvent.BUS.addListener(EvolutionMobScaling::onTargetChange);
        ServerTickEvent.Post.BUS.addListener(EvolutionMobScaling::onServerTick);
        PlayerEvent.PlayerChangedDimensionEvent.BUS.addListener(EvolutionMilestoneHandler::onDimensionChange);
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(EvolutionMilestoneHandler::onLogin);
        LivingDeathEvent.BUS.addListener(EvolutionMilestoneHandler::onBossOrGuardianDeath);
        MobEffectEvent.Added.BUS.addListener(EvolutionMilestoneHandler::onRaidVictory);
        AdvancementEvent.AdvancementEarnEvent.BUS.addListener(EvolutionMilestoneHandler::onAdvancement);
        PlayerTickEvent.Post.BUS.addListener(EvolutionMilestoneHandler::inspectStructures);
        RegisterCommandsEvent.BUS.addListener(EvolutionCommands::register);
        EntityJoinLevelEvent.BUS.addListener(EvolutionRareEvents::onEntityJoin);
        ServerTickEvent.Post.BUS.addListener(EvolutionRareEvents::afterServerTick);
        EntityJoinLevelEvent.BUS.addListener(HorseEnderPearlHandler::rememberMountedThrow);
        EntityTeleportEvent.EnderPearl.BUS.addListener(HorseEnderPearlHandler::moveHorseToPearl);
        EntityLeaveLevelEvent.BUS.addListener(HorseEnderPearlHandler::forgetDiscardedPearl);
        ServerTickEvent.Post.BUS.addListener(HorseEnderPearlHandler::remountAfterVanillaTeleport);
        LivingEntityUseItemEvent.Start.BUS.addListener(TamedAnimalHornHandler::onHornStarted);
        BlockEvent.FarmlandTrampleEvent.BUS.addListener(FeatherFallingFarmlandHandler::onFarmlandTrample);
        PlayerTickEvent.Post.BUS.addListener(StrengthAxeSynergyHandler::onPlayerTick);
        LivingHurtEvent.BUS.addListener(EnvironmentalDamageHandler::onDamage);
        LevelTickEvent.Post.BUS.addListener(event -> {
            if (event.level() instanceof ServerLevel level) {
                for (var entity : level.getAllEntities()) if (entity instanceof AbstractHorse horse) {
                    HorseFrostWalkerHandler.afterHorseTick(horse);
                    HorsePassengerHandler.collectNearbyVillager(horse);
                }
            }
        });
    }
    private ForgeEvents() {}
}
