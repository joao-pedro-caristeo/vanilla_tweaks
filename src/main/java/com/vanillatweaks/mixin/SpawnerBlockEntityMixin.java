package com.vanillatweaks.mixin;

import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Allows the NBT stored by our Silk Touch spawner item to be restored in Survival. */
@Mixin(SpawnerBlockEntity.class)
public abstract class SpawnerBlockEntityMixin {
    @Inject(method = "onlyOpCanSetNbt", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$allowSpawnerItemData(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
