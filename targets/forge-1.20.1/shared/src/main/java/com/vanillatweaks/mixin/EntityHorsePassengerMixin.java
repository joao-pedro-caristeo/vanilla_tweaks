package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityHorsePassengerMixin {
    @Inject(method = "canAddPassenger", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$horseAcceptsTwo(Entity passenger, CallbackInfoReturnable<Boolean> callback) {
        Entity self = (Entity) (Object) this;
        if (ServerConfig.MOUNT_IMPROVEMENTS.get() && ServerConfig.HORSE_DOUBLE_RIDING.get()
                && self instanceof AbstractHorse horse)
            callback.setReturnValue(horse.getPassengers().size() < 2 && (passenger instanceof Player || passenger instanceof Villager));
    }

}
