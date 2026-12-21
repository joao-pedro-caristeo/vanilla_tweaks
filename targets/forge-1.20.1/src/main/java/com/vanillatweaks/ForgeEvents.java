package com.vanillatweaks;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.autotool.AutoToolSwapManager;
import com.vanillatweaks.blocks.SilkTouchSpawnerHandler;
import com.vanillatweaks.damage.EnvironmentalDamageHandler;
import com.vanillatweaks.effects.*;
import com.vanillatweaks.evolution.*;
import com.vanillatweaks.mining.MiningSynergyHandler;
import com.vanillatweaks.mount.*;
import com.vanillatweaks.movement.PowderSnowSynergyHandler;
import com.vanillatweaks.spawner.*;
import com.vanillatweaks.trim.*;
import com.vanillatweaks.toolmode.*;
import com.vanillatweaks.enchantment.ShieldEnchantmentHandler;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.event.*;
import net.minecraftforge.event.entity.*;
import net.minecraftforge.event.entity.living.*;
import net.minecraftforge.event.entity.player.*;
import net.minecraftforge.event.level.BlockEvent;
@Mod.EventBusSubscriber(modid=VanillaTweaks.MOD_ID)
public final class ForgeEvents {
 @SubscribeEvent public static void playerTick(TickEvent.PlayerTickEvent e){
    if(e.phase!=TickEvent.Phase.END)return;
    var event=new Events.PlayerTickEvent.Post(e.player);
    StrengthAxeSynergyHandler.onPlayerTick(event);PowderSnowSynergyHandler.onPlayerTick(event);
    EvolutionMilestoneHandler.inspectStructures(event);TrimEffectHandler.tick(event);
    TrimPickupHandler.tick(event);TrimFortuneHandler.safetyRestore(event);
 }
 @SubscribeEvent public static void entityTick(LivingEvent.LivingTickEvent e){
    var event=new Events.EntityTickEvent.Post(e.getEntity());HorseFrostWalkerHandler.afterHorseTick(event);HorsePassengerHandler.collectNearbyVillager(event);
 }
 @SubscribeEvent public static void serverTick(TickEvent.ServerTickEvent e){
    if(e.phase!=TickEvent.Phase.END)return;var event=new Events.ServerTickEvent.Post(e.getServer());
    EvolutionMobScaling.onServerTick(event);EvolutionRareEvents.afterServerTick(event);HorseEnderPearlHandler.remountAfterVanillaTeleport(event);TrimOreDetectionHandler.cleanup(event);
 }
 @SubscribeEvent public static void join(EntityJoinLevelEvent e){
    var event=new Events.EntityJoinLevelEvent(e.getEntity(),e.getLevel(),e.loadedFromDisk());
    EvolutionMobScaling.onEntityJoin(event);EvolutionRareEvents.onEntityJoin(event);HorseEnderPearlHandler.rememberMountedThrow(event);
 }
 @SubscribeEvent public static void leave(EntityLeaveLevelEvent e){HorseEnderPearlHandler.forgetDiscardedPearl(new Events.EntityLeaveLevelEvent(e.getEntity(),e.getLevel()));}
 @SubscribeEvent public static void target(LivingChangeTargetEvent e){EvolutionMobScaling.onTargetChange(new Events.LivingChangeTargetEvent(e.getEntity(),e.getNewTarget()));}
 @SubscribeEvent public static void death(LivingDeathEvent e){EvolutionMilestoneHandler.onBossOrGuardianDeath(new Events.LivingDeathEvent(e.getEntity()));}
 @SubscribeEvent public static void damage(LivingHurtEvent e){
    var event=new Events.LivingIncomingDamageEvent(e.getEntity(),e.getSource(),e.getAmount());
    EnvironmentalDamageHandler.onDamage(event);TrimDamageHandler.damage(event);
    if(event.isCanceled())e.setCanceled(true);else e.setAmount(event.getAmount());
 }
 @SubscribeEvent public static void knockback(LivingKnockBackEvent e){var event=new Events.LivingKnockBackEvent(e.getEntity(),e.getStrength());TrimDamageHandler.knockback(event);e.setStrength(event.getStrength());}
 @SubscribeEvent public static void shield(ShieldBlockEvent e){
    var event=new Events.LivingShieldBlockEvent(e.getEntity(),e.getDamageSource(),true,0);
    ShieldEnchantmentHandler.blocked(event);
    if(event.shieldDamage()>0){var living=e.getEntity();living.getUseItem().hurtAndBreak((int)event.shieldDamage(),living,l->l.broadcastBreakEvent(l.getUsedItemHand()));}
 }
 @SubscribeEvent public static void drops(LivingDropsEvent e){SpawnerMobInfluenceHandler.onLivingDrops(new Events.LivingDropsEvent(e.getEntity(),e.getDrops()));}
 @SubscribeEvent public static void xpDrop(LivingExperienceDropEvent e){var event=new Events.LivingExperienceDropEvent(e.getEntity(),e.getDroppedExperience());SpawnerMobInfluenceHandler.onExperienceDrop(event);e.setDroppedExperience(event.getDroppedExperience());}
 @SubscribeEvent public static void effectApplicable(MobEffectEvent.Applicable e){TrimPotionHandler.applicable(new Events.MobEffectEvent.Applicable(e.getEntity(),e.getEffectInstance()));}
 @SubscribeEvent public static void effectAdded(MobEffectEvent.Added e){var event=new Events.MobEffectEvent.Added(e.getEntity(),e.getEffectInstance());TrimEffectHandler.effectAdded(event);EvolutionMilestoneHandler.onRaidVictory(event);}
 @SubscribeEvent public static void equipment(LivingEquipmentChangeEvent e){TrimEffectHandler.equipmentChanged(new Events.LivingEquipmentChangeEvent(e.getEntity()));}
 @SubscribeEvent public static void use(LivingEntityUseItemEvent.Start e){TamedAnimalHornHandler.onHornStarted(new Events.LivingEntityUseItemEvent.Start(e.getEntity(),e.getItem()));}
 @SubscribeEvent public static void swap(LivingSwapItemsEvent.Hands e){var event=new Events.LivingSwapItemsEvent.Hands(e.getEntity());ToolModeHandler.swap(event);if(event.isCanceled())e.setCanceled(true);}
 @SubscribeEvent public static void teleport(EntityTeleportEvent.EnderPearl e){HorseEnderPearlHandler.moveHorseToPearl(new Events.EntityTeleportEvent.EnderPearl(e.getPlayer(),e.getPearlEntity(),e.getTargetX(),e.getTargetY(),e.getTargetZ()));}
 @SubscribeEvent public static void trample(BlockEvent.FarmlandTrampleEvent e){var event=new Events.BlockEvent.FarmlandTrampleEvent(e.getEntity());FeatherFallingFarmlandHandler.onFarmlandTrample(event);if(event.isCanceled())e.setCanceled(true);}
 @SubscribeEvent public static void right(PlayerInteractEvent.RightClickBlock e){var event=new Events.PlayerInteractEvent.RightClickBlock(e.getEntity(),e.getLevel(),e.getPos(),e.getHand());SpawnerTweakInteractionHandler.onRightClickSpawner(event);if(event.isCanceled()){e.setCancellationResult(InteractionResult.SUCCESS);e.setCanceled(true);}}
 @SubscribeEvent public static void left(PlayerInteractEvent.LeftClickBlock e){if(e.getAction()==PlayerInteractEvent.LeftClickBlock.Action.START)AutoToolSwapManager.click(new Events.PlayerInteractEvent.LeftClickBlock(e.getEntity(),e.getPos(),Events.PlayerInteractEvent.LeftClickBlock.Action.START));}
 @SubscribeEvent(priority=EventPriority.LOWEST) public static void block(BlockEvent.BreakEvent e){var event=new Events.BlockEvent.BreakEvent(e.getPlayer(),e.getLevel(),e.getPos(),e.getState());TrimFortuneHandler.beforeBreak(event);TrimOreDetectionHandler.breakOre(event);}
 @SubscribeEvent public static void speed(PlayerEvent.BreakSpeed e){var event=new Events.PlayerEvent.BreakSpeed(e.getEntity(),e.getState(),e.getPosition().orElse(null),e.getNewSpeed());MiningSynergyHandler.onBreakSpeed(event);e.setNewSpeed(event.getNewSpeed());}
 @SubscribeEvent public static void pickupXp(PlayerXpEvent.PickupXp e){TrimExperienceHandler.xp(new Events.PlayerXpEvent.PickupXp(e.getEntity(),e.getOrb()));}
 @SubscribeEvent public static void login(PlayerEvent.PlayerLoggedInEvent e){var event=new Events.PlayerEvent.PlayerLoggedInEvent(e.getEntity());TrimEffectHandler.login(event);EvolutionMilestoneHandler.onLogin(event);}
 @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e){AutoToolSwapManager.logout(new Events.PlayerEvent.PlayerLoggedOutEvent(e.getEntity()));}
 @SubscribeEvent public static void respawn(PlayerEvent.PlayerRespawnEvent e){TrimEffectHandler.respawn(new Events.PlayerEvent.PlayerRespawnEvent(e.getEntity()));}
 @SubscribeEvent public static void dimension(PlayerEvent.PlayerChangedDimensionEvent e){var event=new Events.PlayerEvent.PlayerChangedDimensionEvent(e.getEntity(),e.getTo());TrimEffectHandler.dimension(event);EvolutionMilestoneHandler.onDimensionChange(event);}
 @SubscribeEvent public static void command(RegisterCommandsEvent e){EvolutionCommands.register(new Events.RegisterCommandsEvent(e.getDispatcher()));}
}
