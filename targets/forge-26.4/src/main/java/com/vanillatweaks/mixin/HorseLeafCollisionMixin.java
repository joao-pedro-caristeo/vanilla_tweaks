package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class HorseLeafCollisionMixin {
    @Inject(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
            at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$mountedHorsePassesLeavesFromTheSide(BlockGetter level, BlockPos pos,
            CollisionContext context, CallbackInfoReturnable<VoxelShape> callback) {
        BlockBehaviour.BlockStateBase self = (BlockBehaviour.BlockStateBase) (Object) this;
        if (!(self.getBlock() instanceof LeavesBlock) || !(context instanceof EntityCollisionContext entityContext)
                || !(entityContext.getEntity() instanceof AbstractHorse horse)
                || !(horse.getControllingPassenger() instanceof Player)) return;
        if (!ServerConfig.MOUNT_IMPROVEMENTS.get() || !ServerConfig.MOUNTED_HORSE_LEAF_PASSING.get()) return;

        // Leaves remain a solid floor once the horse's hooves are at their upper face.
        if (horse.getBoundingBox().minY < pos.getY() + 0.875D) callback.setReturnValue(Shapes.empty());
    }
}
