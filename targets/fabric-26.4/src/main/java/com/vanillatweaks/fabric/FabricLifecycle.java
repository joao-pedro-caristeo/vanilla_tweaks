package com.vanillatweaks.fabric;
import com.vanillatweaks.autotool.AutoToolSwapManager;
import com.vanillatweaks.effects.StrengthAxeSynergyHandler;
import com.vanillatweaks.evolution.*;
import com.vanillatweaks.mount.*;
import com.vanillatweaks.movement.PowderSnowSynergyHandler;
import com.vanillatweaks.spawner.SpawnerTweakInteractionHandler;
import com.vanillatweaks.trim.*;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;
public final class FabricLifecycle {
    private static final java.util.Map<ServerPlayer,net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>> DIMENSIONS = new java.util.WeakHashMap<>();
    public static void register(){
        ServerTickEvents.END_SERVER_TICK.register(server->{
            var event=new Events.ServerTickEvent.Post(server);
            EvolutionMobScaling.onServerTick(event);
            EvolutionRareEvents.afterServerTick(event);
            TrimOreDetectionHandler.cleanup(event);
            HorseEnderPearlHandler.remountAfterVanillaTeleport(event);
            for(var player:server.getPlayerList().getPlayers()){
                var dimension = player.level().dimension();
                var previous = DIMENSIONS.put(player, dimension);
                if (previous != null && !previous.equals(dimension)) {
                    var changed = new Events.PlayerEvent.PlayerChangedDimensionEvent(player,dimension);
                    EvolutionMilestoneHandler.onDimensionChange(changed);TrimEffectHandler.dimension(changed);
                }
                var tick=new Events.PlayerTickEvent.Post(player);
                StrengthAxeSynergyHandler.onPlayerTick(tick);
                PowderSnowSynergyHandler.onPlayerTick(tick);
                EvolutionMilestoneHandler.inspectStructures(tick);
                TrimEffectHandler.tick(tick);
                TrimPickupHandler.tick(tick);
                TrimFortuneHandler.safetyRestore(tick);
            }
        });
        ServerEntityEvents.ENTITY_LOAD.register((entity,world)->{
            var event=new Events.EntityJoinLevelEvent(entity,world,((EntityLoadState)entity).vanillatweaks$loadedFromDisk());
            EvolutionMobScaling.onEntityJoin(event);
            EvolutionRareEvents.onEntityJoin(event);
            HorseEnderPearlHandler.rememberMountedThrow(event);
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity,world)->HorseEnderPearlHandler.forgetDiscardedPearl(new Events.EntityLeaveLevelEvent(entity,world)));
        ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
            DIMENSIONS.put(handler.player,handler.player.level().dimension());
            var event=new Events.PlayerEvent.PlayerLoggedInEvent(handler.player);
            EvolutionMilestoneHandler.onLogin(event);TrimEffectHandler.login(event);
        });
        ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->AutoToolSwapManager.logout(new Events.PlayerEvent.PlayerLoggedOutEvent(handler.player)));
        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer,newPlayer,alive)->TrimEffectHandler.respawn(new Events.PlayerEvent.PlayerRespawnEvent(newPlayer)));
        CommandRegistrationCallback.EVENT.register((dispatcher,access,env)->EvolutionCommands.register(new Events.RegisterCommandsEvent(dispatcher)));
        AttackBlockCallback.EVENT.register((player,world,hand,pos,face)->{
            if(!world.isClientSide())AutoToolSwapManager.click(new Events.PlayerInteractEvent.LeftClickBlock(player,pos,Events.PlayerInteractEvent.LeftClickBlock.Action.START));
            return InteractionResult.PASS;
        });
        UseBlockCallback.EVENT.register((player,world,hand,hit)->{
            var event=new Events.PlayerInteractEvent.RightClickBlock(player,world,hit.getBlockPos(),hand);
            SpawnerTweakInteractionHandler.onRightClickSpawner(event);
            return event.isCanceled()?InteractionResult.SUCCESS:InteractionResult.PASS;
        });
        PlayerBlockBreakEvents.BEFORE.register((world,player,pos,state,blockEntity)->{
            var event=new Events.BlockEvent.BreakEvent(player,world,pos,state);
            TrimFortuneHandler.beforeBreak(event);TrimOreDetectionHandler.breakOre(event);return !event.isCanceled();
        });
        PlayerBlockBreakEvents.AFTER.register((world,player,pos,state,blockEntity)->AutoToolSwapManager.blockBroken(new Events.BlockEvent.BreakEvent(player,world,pos,state)));
        ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->EvolutionMilestoneHandler.onBossOrGuardianDeath(new Events.LivingDeathEvent(entity)));
    }
    public static void tickEntity(Entity entity){
        var event=new Events.EntityTickEvent.Post(entity);
        HorseFrostWalkerHandler.afterHorseTick(event);
        HorsePassengerHandler.collectNearbyVillager(event);
    }
}