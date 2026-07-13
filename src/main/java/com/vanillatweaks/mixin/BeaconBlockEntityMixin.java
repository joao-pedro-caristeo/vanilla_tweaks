package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.server.level.ServerLevel;
import com.vanillatweaks.beacon.DirectionalBeaconCache;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BeaconBlockEntity.class)
abstract class BeaconBlockEntityMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightBlock(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;)I"))
    private static int vanillatweaks$tintedGlassDoesNotBlock(BlockState state, BlockGetter level, BlockPos pos) {
        if (ServerConfig.BEACON_TINTED_GLASS.get() && state.is(Blocks.TINTED_GLASS)) return 0;
        if (ServerConfig.DIRECTIONAL_BEACON.get() && state.getBlock() instanceof AmethystClusterBlock) return 0;
        return state.getLightBlock(level, pos);
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private static void vanillatweaks$calculateDirectionalPath(Level level, BlockPos pos, BlockState state,
                                                               BeaconBlockEntity beacon, CallbackInfo ci) {
        if (level instanceof ServerLevel serverLevel) DirectionalBeaconCache.tick(serverLevel, beacon);
    }
}
