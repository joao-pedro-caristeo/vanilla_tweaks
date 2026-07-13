package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractHorse.class)
public abstract class HorsePassengerMixin {
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$mountSecondPlayer(Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> callback) {
        AbstractHorse horse = (AbstractHorse) (Object) this;
        if (!ServerConfig.MOUNT_IMPROVEMENTS.get() || !ServerConfig.HORSE_DOUBLE_RIDING.get()
                || !horse.isVehicle() || horse.getPassengers().size() >= 2 || player.isSecondaryUseActive()
                || !player.getItemInHand(hand).isEmpty() || horse.hasPassenger(player) || horse.isBaby()) return;
        if (!horse.level().isClientSide) player.startRiding(horse);
        callback.setReturnValue(InteractionResult.sidedSuccess(horse.level().isClientSide));
    }
}
