package com.vanillatweaks.mixin;

import com.vanillatweaks.mount.HappyGhastHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HappyGhast.class)
public abstract class HappyGhastMixin {
    @Inject(method = "mobInteract", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$bindHorn(Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> callback) {
        if (!player.isSecondaryUseActive() || !player.getItemInHand(hand).is(Items.GOAT_HORN)
                || player.isSpectator() || !HappyGhastHandler.canBind()) return;
        if (player instanceof ServerPlayer serverPlayer) {
            HappyGhastHandler.bind(serverPlayer, (HappyGhast) (Object) this, player.getItemInHand(hand));
        }
        callback.setReturnValue(InteractionResult.SUCCESS);
    }

    @Inject(method = "tick", at = @At("HEAD"))
    private void vanillatweaks$doubleSpeed(CallbackInfo callback) {
        HappyGhast ghast = (HappyGhast) (Object) this;
        if (!ghast.level().isClientSide()) HappyGhastHandler.updateSpeed(ghast);
    }
}
