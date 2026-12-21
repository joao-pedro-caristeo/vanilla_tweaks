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
@Mixin(ThrownEnderpearl.class)
abstract class PearlHooks {
    @Inject(method="onHit",at=@At("HEAD"))
    private void vanillatweaks$pearl(HitResult hit,CallbackInfo ci){
        var pearl=(ThrownEnderpearl)(Object)this;
        if(!pearl.level().isClientSide()&&pearl.getOwner() instanceof ServerPlayer player&&player.isAlive()&&player.level()==pearl.level())
            HorseEnderPearlHandler.moveHorseToPearl(new EntityTeleportEvent.EnderPearl(player,pearl,pearl.getX(),pearl.getY(),pearl.getZ()));
    }
}