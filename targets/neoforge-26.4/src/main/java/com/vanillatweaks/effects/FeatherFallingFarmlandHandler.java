package com.vanillatweaks.effects;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class FeatherFallingFarmlandHandler {
    @SubscribeEvent
    public static void onFarmlandTrample(BlockEvent.FarmlandTrampleEvent event) {
        if (!ServerConfig.FEATHER_FALLING_PROTECTS_FARMLAND.get() || !(event.getEntity() instanceof LivingEntity living)) return;
        var registry = living.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        int level = EnchantmentHelper.getItemEnchantmentLevel(registry.getOrThrow(Enchantments.FEATHER_FALLING),
                living.getItemBySlot(EquipmentSlot.FEET));
        if (level > 0) event.setCanceled(true);
    }
    private FeatherFallingFarmlandHandler() {}
}
