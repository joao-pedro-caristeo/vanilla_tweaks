package com.vanillatweaks.mount;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class HorseFrostWalkerHandler {
    private static final Map<AbstractHorse, BlockPos> LAST_EFFECT_POSITIONS = new WeakHashMap<>();

    @SubscribeEvent
    public static void afterHorseTick(EntityTickEvent.Post event) {
        if (!ServerConfig.MOUNT_IMPROVEMENTS.get() || !ServerConfig.HORSE_RIDER_FROST_WALKER.get()
                || !(event.getEntity() instanceof AbstractHorse horse) || !(horse.level() instanceof ServerLevel level)
                || !(horse.getControllingPassenger() instanceof Player rider)) return;

        BlockPos current = horse.blockPosition();
        if (current.equals(LAST_EFFECT_POSITIONS.put(horse, current.immutable()))) return;

        var frostWalker = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FROST_WALKER);
        ItemStack riderBoots = rider.getItemBySlot(EquipmentSlot.FEET);
        ItemStack horseArmor = horse.getBodyArmorItem();
        int riderLevel = EnchantmentHelper.getItemEnchantmentLevel(frostWalker, riderBoots);
        int armorLevel = EnchantmentHelper.getItemEnchantmentLevel(frostWalker, horseArmor);
        ItemStack source = armorLevel > riderLevel ? horseArmor : riderBoots;
        if (Math.max(riderLevel, armorLevel) > 0)
            EnchantmentHelper.runLocationChangedEffects(level, source, horse, EquipmentSlot.FEET);
    }

    private HorseFrostWalkerHandler() {}
}
