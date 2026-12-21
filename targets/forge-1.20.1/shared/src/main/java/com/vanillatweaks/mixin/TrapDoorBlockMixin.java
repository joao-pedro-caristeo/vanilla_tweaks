package com.vanillatweaks.mixin;

import com.vanillatweaks.blocks.DoubleDoorSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TrapDoorBlock.class)
abstract class TrapDoorBlockMixin {
    @Inject(method = "use", at = @At("RETURN"))
    private void vanillatweaks$doubleTrapdoor(BlockState state, Level level, BlockPos pos, Player player,
                                               net.minecraft.world.InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
        if (cir.getReturnValue() != InteractionResult.PASS)
            DoubleDoorSupport.syncTrapdoor(state, level, pos, player);
    }
}
