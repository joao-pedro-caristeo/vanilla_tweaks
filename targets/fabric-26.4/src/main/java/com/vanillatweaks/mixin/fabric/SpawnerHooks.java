package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.fabric.*;
import com.vanillatweaks.fabric.Events.*;
import com.vanillatweaks.trim.*;
import com.vanillatweaks.evolution.*;
import com.vanillatweaks.mount.*;
import com.vanillatweaks.spawner.*;
import com.vanillatweaks.blocks.*;
import com.vanillatweaks.effects.*;
import com.vanillatweaks.enchantment.*;
import com.vanillatweaks.damage.*;
import com.vanillatweaks.mining.*;
import com.vanillatweaks.toolmode.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.*;
@Mixin(BaseSpawner.class)
abstract class SpawnerHooks {
    @WrapOperation(method="serverTick",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;tryAddFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean vanillatweaks$spawn(ServerLevel level,Entity entity,Operation<Boolean> original,ServerLevel world,BlockPos pos){
        if(entity instanceof LivingEntity living&&world.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner)
            SpawnerMobInfluenceHandler.onFinalizeSpawn(new FinalizeSpawnEvent(living,com.mojang.datafixers.util.Either.left(spawner)));
        return original.call(level,entity);
    }
    @WrapOperation(method="serverTick",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;levelEvent(ILnet/minecraft/core/BlockPos;I)V"))
    private void vanillatweaks$sound(ServerLevel level,int type,BlockPos pos,int data,Operation<Void> original){
        if(type==2004&&com.vanillatweaks.config.ServerConfig.SPAWNER_TWEAKS.get()&&level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.SpawnerBlockEntity spawner){
            var tweaks=spawner.getAttachedOrCreate(SpawnerTweakAttachments.SPAWNER_TWEAKS);
            if(level.getRandom().nextDouble()<SpawnerTweakEngine.woolSoundMuteChance(tweaks))return;
        }
        original.call(level,type,pos,data);
    }
}