package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.mount.HorseEnderPearlHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(ThrownEnderpearl.class)
public abstract class FabricPearlMixin {
 @Inject(method="onHit",at=@At("HEAD"))
 private void vt$pearl(HitResult result,CallbackInfo ci){
    ThrownEnderpearl pearl=(ThrownEnderpearl)(Object)this;
    if(!pearl.level().isClientSide&&pearl.getOwner() instanceof ServerPlayer p&&p.connection.isAcceptingMessages()&&p.level()==pearl.level()&&!p.isSleeping())
        HorseEnderPearlHandler.moveHorseToPearl(new Events.EntityTeleportEvent.EnderPearl(p,pearl,pearl.getX(),pearl.getY(),pearl.getZ()));
 }
}
