package com.vanillatweaks;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.autotool.AutoToolSwapManager;
import com.vanillatweaks.effects.*;
import com.vanillatweaks.evolution.*;
import com.vanillatweaks.mount.*;
import com.vanillatweaks.movement.PowderSnowSynergyHandler;
import com.vanillatweaks.spawner.*;
import com.vanillatweaks.trim.*;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.event.player.*;
import net.fabricmc.fabric.api.entity.event.v1.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.world.InteractionResult;
public final class FabricEvents {
 public static void register(){
    ServerTickEvents.END_SERVER_TICK.register(server->{
        for(var p:server.getPlayerList().getPlayers()){
            var e=new Events.PlayerTickEvent.Post(p);
            StrengthAxeSynergyHandler.onPlayerTick(e);PowderSnowSynergyHandler.onPlayerTick(e);
            EvolutionMilestoneHandler.inspectStructures(e);TrimEffectHandler.tick(e);TrimPickupHandler.tick(e);TrimFortuneHandler.safetyRestore(e);
        }
        var e=new Events.ServerTickEvent.Post(server);
        EvolutionMobScaling.onServerTick(e);EvolutionRareEvents.afterServerTick(e);HorseEnderPearlHandler.remountAfterVanillaTeleport(e);TrimOreDetectionHandler.cleanup(e);
    });
    ServerEntityEvents.ENTITY_LOAD.register((entity,world)->{
        var e=new Events.EntityJoinLevelEvent(entity,world,true);
        EvolutionMobScaling.onEntityJoin(e);HorseEnderPearlHandler.rememberMountedThrow(e);
    });
    ServerEntityEvents.ENTITY_UNLOAD.register((entity,world)->HorseEnderPearlHandler.forgetDiscardedPearl(new Events.EntityLeaveLevelEvent(entity,world)));
    ServerLivingEntityEvents.AFTER_DEATH.register((entity,source)->EvolutionMilestoneHandler.onBossOrGuardianDeath(new Events.LivingDeathEvent(entity)));
    UseBlockCallback.EVENT.register((player,world,hand,hit)->{
        var e=new Events.PlayerInteractEvent.RightClickBlock(player,world,hit.getBlockPos(),hand);SpawnerTweakInteractionHandler.onRightClickSpawner(e);return e.isCanceled()?InteractionResult.SUCCESS:InteractionResult.PASS;
    });
    AttackBlockCallback.EVENT.register((player,world,hand,pos,dir)->{
        if(!world.isClientSide)AutoToolSwapManager.click(new Events.PlayerInteractEvent.LeftClickBlock(player,pos,Events.PlayerInteractEvent.LeftClickBlock.Action.START));return InteractionResult.PASS;
    });
    PlayerBlockBreakEvents.BEFORE.register((world,player,pos,state,be)->{
        var e=new Events.BlockEvent.BreakEvent(player,world,pos,state);TrimFortuneHandler.beforeBreak(e);TrimOreDetectionHandler.breakOre(e);return true;
    });
    ServerPlayConnectionEvents.JOIN.register((handler,sender,server)->{
        var e=new Events.PlayerEvent.PlayerLoggedInEvent(handler.player);EvolutionMilestoneHandler.onLogin(e);TrimEffectHandler.login(e);
    });
    ServerPlayConnectionEvents.DISCONNECT.register((handler,server)->AutoToolSwapManager.logout(new Events.PlayerEvent.PlayerLoggedOutEvent(handler.player)));
    ServerPlayerEvents.COPY_FROM.register((old,p,alive)->com.vanillatweaks.legacy.LegacyData.of(p).merge(com.vanillatweaks.legacy.LegacyData.of(old)));
    ServerPlayerEvents.AFTER_RESPAWN.register((old,p,alive)->TrimEffectHandler.respawn(new Events.PlayerEvent.PlayerRespawnEvent(p)));
    ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((p,from,to)->{
        var e=new Events.PlayerEvent.PlayerChangedDimensionEvent(p,to.dimension());TrimEffectHandler.dimension(e);EvolutionMilestoneHandler.onDimensionChange(e);
    });
    CommandRegistrationCallback.EVENT.register((dispatcher,access,env)->EvolutionCommands.register(new Events.RegisterCommandsEvent(dispatcher)));
 }
}
