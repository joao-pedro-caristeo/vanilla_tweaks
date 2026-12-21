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
@Mixin(LivingEntity.class)
abstract class LivingHooks {
    @WrapMethod(method="hurtServer")
    private boolean vanillatweaks$hurt(ServerLevel level,DamageSource source,float amount,Operation<Boolean> original){
        var entity=(LivingEntity)(Object)this;
        var event=new LivingIncomingDamageEvent(entity,source,amount);
        EnvironmentalDamageHandler.onDamage(event);TrimDamageHandler.damage(event);
        return !event.isCanceled()&&original.call(level,source,event.getAmount());
    }
    @ModifyVariable(method="knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V",at=@At("HEAD"),ordinal=0,argsOnly=true)
    private double vanillatweaks$knockback(double strength){
        var event=new LivingKnockBackEvent((LivingEntity)(Object)this,(float)strength);
        TrimDamageHandler.knockback(event);return event.getStrength();
    }
    @WrapOperation(method="applyItemBlocking",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/component/BlocksAttacks;hurtBlockingItem(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;F)V"))
    private void vanillatweaks$blockShield(net.minecraft.world.item.component.BlocksAttacks component,Level level,ItemStack stack,LivingEntity entity,InteractionHand hand,float amount,Operation<Void> original,ServerLevel world,DamageSource source,float incoming){
        var event=new LivingShieldBlockEvent(entity,source,true,amount);
        ShieldEnchantmentHandler.blocked(event);original.call(component,level,stack,entity,hand,event.shieldDamage());
    }
    @Inject(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("HEAD"))
    private void vanillatweaks$effectApply(MobEffectInstance effect,Entity source,CallbackInfoReturnable<Boolean> cir){
        TrimPotionHandler.applicable(new MobEffectEvent.Applicable((LivingEntity)(Object)this,effect));
    }
    @Inject(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("RETURN"))
    private void vanillatweaks$effectAdd(MobEffectInstance effect,Entity source,CallbackInfoReturnable<Boolean> cir){
        if(cir.getReturnValueZ()){
            var event=new MobEffectEvent.Added((LivingEntity)(Object)this,effect);
            TrimEffectHandler.effectAdded(event);EvolutionMilestoneHandler.onRaidVictory(event);
        }
    }
    @Inject(method="collectEquipmentChanges",at=@At("RETURN"))
    private void vanillatweaks$equipment(CallbackInfoReturnable<Map<EquipmentSlot,ItemStack>> cir){
        if(cir.getReturnValue()!=null&&!cir.getReturnValue().isEmpty())
            TrimEffectHandler.equipmentChanged(new LivingEquipmentChangeEvent((LivingEntity)(Object)this));
    }
    @Inject(method="startUsingItem",at=@At("RETURN"))
    private void vanillatweaks$start(InteractionHand hand,CallbackInfo ci){
        var entity=(LivingEntity)(Object)this;
        if(entity.isUsingItem())TamedAnimalHornHandler.onHornStarted(new LivingEntityUseItemEvent.Start(entity,entity.getUseItem()));
    }
    @WrapOperation(method="dropExperience",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"))
    private void vanillatweaks$xp(ServerLevel level,Vec3 pos,int amount,Operation<Void> original){
        var event=new LivingExperienceDropEvent((LivingEntity)(Object)this,amount);
        SpawnerMobInfluenceHandler.onExperienceDrop(event);original.call(level,pos,event.getDroppedExperience());
    }
    @WrapMethod(method="dropAllDeathLoot")
    private void vanillatweaks$drops(ServerLevel level,DamageSource source,Operation<Void> original){
        DropScope.DYING.set((LivingEntity)(Object)this);
        try{original.call(level,source);}finally{DropScope.DYING.remove();}
    }
}