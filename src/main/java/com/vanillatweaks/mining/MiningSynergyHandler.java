package com.vanillatweaks.mining;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.tags.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class MiningSynergyHandler {
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        ItemStack tool = player.getMainHandItem();
        float speed = event.getNewSpeed();
        boolean advanced = tool.is(Items.NETHERITE_PICKAXE) && level(player, Enchantments.EFFICIENCY) >= 5
                && amplifier(player, MobEffects.DIG_SPEED) >= 1;

        if (advanced && ServerConfig.HASTE_INSTANT_MINE.get() && event.getState().is(ModTags.HASTE_INSTANT_MINE_BLOCKS))
            speed = instantSpeed(event, player, speed, 31F);
        if (advanced && event.getState().is(ModTags.HEAVY_MINING_BLOCKS)) {
            double multiplier = amplifier(player, MobEffects.DAMAGE_BOOST) >= 1 && ServerConfig.HEAVY_MINING_STRENGTH.get()
                    ? ServerConfig.HEAVY_STRENGTH_MULTIPLIER.get() : ServerConfig.OBSIDIAN_HASTE_MULTIPLIER.get();
            speed *= (float) multiplier;
        }
        if (player.isEyeInFluid(FluidTags.WATER) && !hasAquaAffinity(player)) {
            if (ServerConfig.CONDUIT_MINING.get() && player.hasEffect(MobEffects.CONDUIT_POWER)) {
                speed *= 5F;
                if (!player.onGround()) speed *= 5F;
            }
            else if (ServerConfig.WATER_BREATHING_MINING.get() && player.onGround() && player.hasEffect(MobEffects.WATER_BREATHING)) speed *= 5F;
        }
        if (ServerConfig.SILK_TOUCH_GLASS_MINING.get() && event.getState().is(ModTags.INSTANT_MINE_GLASS)
                && isAllowedGlassTool(tool) && level(player, Enchantments.SILK_TOUCH) > 0)
            speed = instantSpeed(event, player, speed, 101F);
        event.setNewSpeed(speed);
    }

    private static float instantSpeed(PlayerEvent.BreakSpeed e, Player p, float current, float divisor) {
        float hardness = e.getState().getDestroySpeed(p.level(), e.getPosition().orElse(p.blockPosition()));
        return Math.max(current, hardness * divisor);
    }
    private static boolean isAllowedGlassTool(ItemStack s) {
        return s.is(Items.DIAMOND_PICKAXE) || s.is(Items.DIAMOND_AXE) || s.is(Items.DIAMOND_SHOVEL)
                || s.is(Items.NETHERITE_PICKAXE) || s.is(Items.NETHERITE_AXE) || s.is(Items.NETHERITE_SHOVEL);
    }
    private static int level(Player p, ResourceKey<Enchantment> key) {
        Holder<Enchantment> enchantment = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
        return EnchantmentHelper.getItemEnchantmentLevel(enchantment, p.getMainHandItem());
    }
    private static boolean hasAquaAffinity(Player p) {
        Holder<Enchantment> enchantment = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.AQUA_AFFINITY);
        return EnchantmentHelper.getEnchantmentLevel(enchantment, p) > 0;
    }
    private static int amplifier(Player p, Holder<MobEffect> effect) {
        var instance = p.getEffect(effect);
        return instance == null ? -1 : instance.getAmplifier();
    }
    private MiningSynergyHandler() {}
}
