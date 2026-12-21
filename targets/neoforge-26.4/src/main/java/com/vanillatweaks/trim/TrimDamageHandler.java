package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.tags.ModTags;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TrimDamageHandler {
    @SubscribeEvent
    public static void damage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        TrimLoadout loadout = TrimSynergyManager.get(player);
        double multiplier = 1.0;
        int iron = TrimRules.material(TrimMaterials.IRON) ? loadout.materialTier(TrimMaterials.IRON) : 0;
        if (iron > 0 && event.getSource().is(ModTags.PHYSICAL_DAMAGE_SOURCES)) multiplier *= iron == 2 ? .92 : .96;
        int netherite = TrimRules.material(TrimMaterials.NETHERITE) ? loadout.materialTier(TrimMaterials.NETHERITE) : 0;
        if (netherite > 0 && event.getSource().is(ModTags.EXPLOSION_DAMAGE_SOURCES)) multiplier *= netherite == 2 ? .80 : .90;
        if (multiplier != 1.0) event.setAmount((float) (event.getAmount() * multiplier));
    }

    @SubscribeEvent
    public static void knockback(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !TrimRules.material(TrimMaterials.NETHERITE)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.NETHERITE);
        if (tier > 0) event.setStrength(event.getStrength() * (tier == 2 ? .80F : .90F));
    }
    private TrimDamageHandler() {}
}
