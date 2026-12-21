package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.damage.EnvironmentalDamageHandler;
import com.vanillatweaks.trim.*;
import com.vanillatweaks.mount.*;
import com.vanillatweaks.spawner.*;
import com.vanillatweaks.evolution.EvolutionMilestoneHandler;
import com.vanillatweaks.enchantment.ShieldEnchantmentHandler;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(LivingEntity.class)
public abstract class FabricLivingMixin {
 @ModifyVariable(method="hurt",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private float vt$damage(float amount,DamageSource source,float original){
    var e=new Events.LivingIncomingDamageEvent((LivingEntity)(Object)this,source,amount);
    EnvironmentalDamageHandler.onDamage(e);TrimDamageHandler.damage(e);return e.isCanceled()?0:e.getAmount();
 }
 @ModifyVariable(method="knockback",at=@At("HEAD"),argsOnly=true,ordinal=0)
 private double vt$knockback(double strength){
    var e=new Events.LivingKnockBackEvent((LivingEntity)(Object)this,(float)strength);TrimDamageHandler.knockback(e);return e.getStrength();
 }
 @Inject(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("HEAD"))
 private void vt$applicable(MobEffectInstance effect,Entity source,CallbackInfoReturnable<Boolean> cir){TrimPotionHandler.applicable(new Events.MobEffectEvent.Applicable((LivingEntity)(Object)this,effect));}
 @Inject(method="addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",at=@At("RETURN"))
 private void vt$added(MobEffectInstance effect,Entity source,CallbackInfoReturnable<Boolean> cir){
    if(cir.getReturnValue()){var e=new Events.MobEffectEvent.Added((LivingEntity)(Object)this,effect);TrimEffectHandler.effectAdded(e);EvolutionMilestoneHandler.onRaidVictory(e);}
 }
 @Inject(method="startUsingItem",at=@At("TAIL"))
 private void vt$use(InteractionHand hand,CallbackInfo ci){LivingEntity e=(LivingEntity)(Object)this;if(e.isUsingItem())TamedAnimalHornHandler.onHornStarted(new Events.LivingEntityUseItemEvent.Start(e,e.getUseItem()));}
 @Inject(method="tick",at=@At("TAIL"))
 private void vt$horse(CallbackInfo ci){var e=new Events.EntityTickEvent.Post((LivingEntity)(Object)this);HorseFrostWalkerHandler.afterHorseTick(e);HorsePassengerHandler.collectNearbyVillager(e);}
 @ModifyArg(method="dropExperience",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/ExperienceOrb;award(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;I)V"),index=2)
 private int vt$xp(int xp){var e=new Events.LivingExperienceDropEvent((LivingEntity)(Object)this,xp);SpawnerMobInfluenceHandler.onExperienceDrop(e);return e.getDroppedExperience();}
 @Redirect(method="hurt",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;hurtCurrentlyUsedShield(F)V"))
 private void vt$shield(LivingEntity living,float amount,DamageSource source,float original){
    var e=new Events.LivingShieldBlockEvent(living,source,true,amount);ShieldEnchantmentHandler.blocked(e);
    living.hurtCurrentlyUsedShield(e.shieldDamage());
 }
}
