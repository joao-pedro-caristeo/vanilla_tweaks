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
@Mixin(Block.class)
abstract class BlockDropHooks {
    @WrapMethod(method="dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)V")
    private static void vanillatweaks$drop(BlockState state,Level level,BlockPos pos,BlockEntity blockEntity,Entity breaker,ItemStack tool,Operation<Void> original){
        if(!(level instanceof ServerLevel server)){original.call(state,level,pos,blockEntity,breaker,tool);return;}
        var event=new BlockDropsEvent(server,breaker,pos,state,blockEntity,tool,new ArrayList<>(),0);
        try {
            SilkTouchSpawnerHandler.onBlockDrops(event);
            if(event.getDrops().isEmpty())original.call(state,level,pos,blockEntity,breaker,tool);
            else{
                for(var drop:event.getDrops())Block.popResource(level,pos,drop.getItem());
                state.spawnAfterBreak(server,pos,tool,false,breaker);
            }
        }finally{TrimFortuneHandler.afterDrops(event);}
    }
}