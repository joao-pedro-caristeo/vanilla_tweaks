package com.vanillatweaks.damage;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;


import net.minecraftforge.event.entity.living.LivingHurtEvent;

public final class EnvironmentalDamageHandler {
    public static boolean onDamage(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) return false;
        if (ServerConfig.FIRE_RESISTANCE_MAGMA.get() && event.getSource().is(DamageTypes.HOT_FLOOR)
                && player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return true;
        }
        if (ServerConfig.SLOW_FALLING_ELYTRA.get() && event.getSource().is(DamageTypes.FLY_INTO_WALL)
                && player.isFallFlying() && player.hasEffect(MobEffects.SLOW_FALLING))
            event.setAmount(event.getAmount() * ServerConfig.ELYTRA_DAMAGE_MULTIPLIER.get().floatValue());
        if (ServerConfig.FEATHER_FALLING_BERRY_BUSH.get() && event.getSource().is(DamageTypes.SWEET_BERRY_BUSH)) {
            var reg = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            int level = EnchantmentHelper.getItemEnchantmentLevel(reg.getOrThrow(Enchantments.FEATHER_FALLING), player.getItemBySlot(EquipmentSlot.FEET));
            if (level >= 4) return true;
            else if (level > 0) event.setAmount(event.getAmount() * (1F - level * .25F));
        }
        return false;
    }
    private EnvironmentalDamageHandler() {}
}
