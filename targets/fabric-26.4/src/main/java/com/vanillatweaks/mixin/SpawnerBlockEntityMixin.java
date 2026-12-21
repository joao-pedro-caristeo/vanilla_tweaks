package com.vanillatweaks.mixin;

import net.minecraft.world.level.block.entity.BlockEntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Allows the NBT stored by our Silk Touch spawner item to be restored in Survival. */
@Mixin(BlockEntityType.class)
public abstract class SpawnerBlockEntityMixin {
    @Inject(method = "onlyOpCanSetNbt", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$allowSpawnerItemData(CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this == net.minecraft.world.level.block.entity.BlockEntityTypes.MOB_SPAWNER) cir.setReturnValue(false);
    }
}
