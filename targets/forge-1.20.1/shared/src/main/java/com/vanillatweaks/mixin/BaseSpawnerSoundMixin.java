package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.spawner.*;
import com.vanillatweaks.legacy.Events;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BaseSpawner;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(BaseSpawner.class)
public abstract class BaseSpawnerSoundMixin {
    @Redirect(method="serverTick",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;levelEvent(ILnet/minecraft/core/BlockPos;I)V"))
    private void vt$muffle(ServerLevel level,int type,BlockPos pos,int data){
        double chance=0;
        if(type==2004&&ServerConfig.SPAWNER_TWEAKS.get() && level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)
            chance=SpawnerTweakEngine.woolSoundMuteChance(SpawnerTweakAttachments.get(spawner));
        if(chance<=0||level.random.nextDouble()>=chance)level.levelEvent(type,pos,data);
    }
    @Redirect(method="serverTick",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;tryAddFreshEntityWithPassengers(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean vt$influence(ServerLevel level,Entity entity,ServerLevel original,BlockPos pos){
        if(entity instanceof LivingEntity living && level.getBlockEntity(pos) instanceof SpawnerBlockEntity be)
            SpawnerMobInfluenceHandler.onFinalizeSpawn(new Events.FinalizeSpawnEvent(living,Either.left(be)));
        return level.tryAddFreshEntityWithPassengers(entity);
    }
}
