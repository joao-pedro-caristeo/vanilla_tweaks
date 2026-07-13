package com.vanillatweaks.mixin;

import com.mojang.datafixers.util.Either;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.spawner.SpawnerTweakAttachments;
import com.vanillatweaks.spawner.SpawnerTweakData;
import com.vanillatweaks.spawner.SpawnerTweakEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Vanilla behavior being changed: on every successful spawn cycle, {@code BaseSpawner#serverTick}
 * unconditionally calls {@code ServerLevel#levelEvent(2004, pos, 0)} to play the spawner's puff
 * sound/particles. This call has no volume parameter and is not wrapped by any event.
 *
 * Why NeoForge hooks were insufficient: there is no event or extension point around a Spawner's
 * own ambient sound cue; muting or lowering it can only be done by intercepting this exact call.
 *
 * What is intercepted: {@code BaseSpawner#serverTick}'s call to
 * {@code ServerLevel#levelEvent(int, BlockPos, int)}, redirected so that Wool can
 * probabilistically skip it (never entirely, capped by {@code spawnerTweaksWoolSoundMaxPercent}).
 * Every other spawner (no Wool applied) forwards the call unchanged, so compatibility with other
 * mods reacting to this level event is fully preserved.
 */
@Mixin(BaseSpawner.class)
abstract class BaseSpawnerSoundMixin {
    @Shadow
    public Either<BlockEntity, Entity> getOwner() {
        return null;
    }

    @Redirect(
        method = "serverTick",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;levelEvent(ILnet/minecraft/core/BlockPos;I)V")
    )
    private void vanillatweaks$muffleSpawnSound(ServerLevel serverLevel, int type, BlockPos pos, int data) {
        double muteChance = 0.0;
        if (ServerConfig.SPAWNER_TWEAKS.get()) {
            Either<BlockEntity, Entity> owner = getOwner();
            BlockEntity blockEntity = owner == null ? null : owner.left().orElse(null);
            if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                SpawnerTweakData tweakData = spawnerBlockEntity.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
                muteChance = SpawnerTweakEngine.woolSoundMuteChance(tweakData);
            }
        }
        if (muteChance <= 0 || serverLevel.getRandom().nextDouble() >= muteChance) {
            serverLevel.levelEvent(type, pos, data);
        }
    }
}
