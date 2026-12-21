package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.effects.FeatherFallingFarmlandHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(FarmBlock.class)
public abstract class FabricFarmMixin {
 @Redirect(method="fallOn",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/FarmBlock;turnToDirt(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"))
 private void vt$trample(Entity entity,BlockState state,Level level,BlockPos pos){var e=new Events.BlockEvent.FarmlandTrampleEvent(entity);FeatherFallingFarmlandHandler.onFarmlandTrample(e);if(!e.isCanceled())FarmBlock.turnToDirt(entity,state,level,pos);}
}
