package com.vanillatweaks.mixin;
import com.vanillatweaks.blocks.SilkTouchSpawnerHandler;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.trim.TrimFortuneHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.List;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Block.class)
public abstract class LegacyBlockDropsMixin {
 @Inject(method="getDrops(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",at=@At("RETURN"),cancellable=true)
 private static void vt$drops(BlockState state,ServerLevel level,BlockPos pos,BlockEntity be,Entity breaker,ItemStack tool,CallbackInfoReturnable<List<ItemStack>> cir){
    List<ItemEntity> drops=new ArrayList<>();for(ItemStack stack:cir.getReturnValue())drops.add(new ItemEntity(level,pos.getX()+.5,pos.getY()+.5,pos.getZ()+.5,stack));
    var event=new Events.BlockDropsEvent(level,breaker,pos,state,be,tool,drops,0);
    SilkTouchSpawnerHandler.onBlockDrops(event);TrimFortuneHandler.afterDrops(event);
    cir.setReturnValue(new ArrayList<>(event.getDrops().stream().map(ItemEntity::getItem).toList()));
 }
}
