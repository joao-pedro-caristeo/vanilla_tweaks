package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Player.class)
abstract class PlayerShieldCooldownMixin {
    @ModifyArg(method = "disableShield", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/Item;I)V"), index = 1)
    private int vanillatweaks$strengthShieldRecovery(int vanillaTicks) {
        Player player = (Player) (Object) this;
        var strength = player.getEffect(MobEffects.DAMAGE_BOOST);
        return ServerConfig.STRENGTH_SHIELD_RECOVERY.get() && strength != null && strength.getAmplifier() >= 1
                ? ServerConfig.STRENGTH_SHIELD_DISABLE_TICKS.get()
                : vanillaTicks;
    }
}
