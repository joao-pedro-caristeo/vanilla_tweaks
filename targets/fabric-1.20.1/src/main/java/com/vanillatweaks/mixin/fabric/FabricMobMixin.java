package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.evolution.EvolutionMobScaling;
import net.minecraft.world.entity.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(Mob.class)
public abstract class FabricMobMixin {
 @Inject(method="setTarget",at=@At("TAIL"))
 private void vt$target(LivingEntity target,CallbackInfo ci){EvolutionMobScaling.onTargetChange(new Events.LivingChangeTargetEvent((Mob)(Object)this,target));}
}
