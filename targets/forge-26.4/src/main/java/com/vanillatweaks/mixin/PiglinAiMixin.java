package com.vanillatweaks.mixin;

import com.vanillatweaks.trim.TrimRules;
import com.vanillatweaks.trim.TrimSynergyManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PiglinAi.class)
public abstract class PiglinAiMixin {
    @Inject(method = "isWearingSafeArmor", at = @At("HEAD"), cancellable = true)
    private static void vanillatweaks$goldTrimNeutrality(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof ServerPlayer player && TrimRules.material(TrimMaterials.GOLD)
                && TrimSynergyManager.get(player).materialTier(TrimMaterials.GOLD) > 0) cir.setReturnValue(true);
    }
}
