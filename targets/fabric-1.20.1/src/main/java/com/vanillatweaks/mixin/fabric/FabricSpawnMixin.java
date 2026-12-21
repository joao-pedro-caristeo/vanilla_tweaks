package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.evolution.EvolutionRareEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ServerLevel.class)
public abstract class FabricSpawnMixin {
 @Inject(method="addFreshEntity",at=@At("RETURN"))
 private void vt$spawn(Entity e,CallbackInfoReturnable<Boolean> cir){if(cir.getReturnValue())EvolutionRareEvents.onEntityJoin(new Events.EntityJoinLevelEvent(e,(ServerLevel)(Object)this,false));}
}
