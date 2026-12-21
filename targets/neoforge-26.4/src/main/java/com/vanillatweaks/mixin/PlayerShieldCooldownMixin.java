package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemCooldowns;
import net.minecraft.world.item.component.BlocksAttacks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
@Mixin(BlocksAttacks.class)
abstract class PlayerShieldCooldownMixin {
    @Redirect(method = "disable", at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemCooldowns;addCooldown(Lnet/minecraft/world/item/ItemStack;I)V"))
    private void vanillatweaks$strengthShieldRecovery(ItemCooldowns cooldowns, ItemStack stack, int vanillaTicks,
            ServerLevel level, LivingEntity user, float baseSeconds, ItemStack blockingWith) {
        var strength=user.getEffect(MobEffects.STRENGTH);
        int ticks=ServerConfig.STRENGTH_SHIELD_RECOVERY.get() && strength != null && strength.getAmplifier() >= 1
                ? ServerConfig.STRENGTH_SHIELD_DISABLE_TICKS.get():vanillaTicks;
        cooldowns.addCooldown(stack,ticks);
    }
}
