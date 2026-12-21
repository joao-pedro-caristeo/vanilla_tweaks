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
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class EnvironmentalDamageHandler {
    @SubscribeEvent
    public static void onDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (ServerConfig.FIRE_RESISTANCE_MAGMA.get() && event.getSource().is(DamageTypes.HOT_FLOOR)
                && player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            event.setCanceled(true);
            return;
        }
        if (ServerConfig.SLOW_FALLING_ELYTRA.get() && event.getSource().is(DamageTypes.FLY_INTO_WALL)
                && player.isFallFlying() && player.hasEffect(MobEffects.SLOW_FALLING))
            event.setAmount(event.getAmount() * ServerConfig.ELYTRA_DAMAGE_MULTIPLIER.get().floatValue());
        if (ServerConfig.FEATHER_FALLING_BERRY_BUSH.get() && event.getSource().is(DamageTypes.SWEET_BERRY_BUSH)) {
            var reg = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
            int level = EnchantmentHelper.getItemEnchantmentLevel(reg.getOrThrow(Enchantments.FEATHER_FALLING), player.getItemBySlot(EquipmentSlot.FEET));
            if (level >= 4) event.setCanceled(true);
            else if (level > 0) event.setAmount(event.getAmount() * (1F - level * .25F));
        }
    }
    private EnvironmentalDamageHandler() {}
}
