package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.fabric.*;
import com.vanillatweaks.fabric.Events.*;
import com.vanillatweaks.trim.*;
import com.vanillatweaks.evolution.*;
import com.vanillatweaks.mount.*;
import com.vanillatweaks.spawner.*;
import com.vanillatweaks.blocks.*;
import com.vanillatweaks.effects.*;
import com.vanillatweaks.enchantment.*;
import com.vanillatweaks.damage.*;
import com.vanillatweaks.mining.*;
import com.vanillatweaks.toolmode.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.*;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import java.util.*;
@Mixin(Entity.class)
abstract class EntityHooks implements EntityLoadState {
    @Unique private boolean vanillatweaks$loaded;
    @Inject(method="load",at=@At("HEAD"))
    private void vanillatweaks$load(net.minecraft.world.level.storage.ValueInput tag,CallbackInfo ci){vanillatweaks$loaded=true;}
    public boolean vanillatweaks$loadedFromDisk(){return vanillatweaks$loaded;}
    @Inject(method="spawnAtLocation(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/entity/item/ItemEntity;",at=@At("RETURN"))
    private void vanillatweaks$drop(ServerLevel level,ItemStack stack,Vec3 offset,CallbackInfoReturnable<ItemEntity> cir){
        var dying=DropScope.DYING.get();
        if(dying==(Object)this&&cir.getReturnValue()!=null)
            SpawnerMobInfluenceHandler.onLivingDrops(new LivingDropsEvent(dying,List.of(cir.getReturnValue())));
    }
}