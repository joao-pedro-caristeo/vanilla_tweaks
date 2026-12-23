package com.vanillatweaks.mixin;

import com.vanillatweaks.mount.HappyGhastHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InstrumentItem.class)
public abstract class GoatHornHappyGhastMixin {
    @Inject(method = "use", at = @At("RETURN"))
    private void vanillatweaks$callHappyGhast(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> callback) {
        if (callback.getReturnValue().consumesAction() && player instanceof ServerPlayer serverPlayer
                && player.getItemInHand(hand).is(Items.GOAT_HORN)) {
            HappyGhastHandler.call(serverPlayer, player.getItemInHand(hand));
        }
    }
}
