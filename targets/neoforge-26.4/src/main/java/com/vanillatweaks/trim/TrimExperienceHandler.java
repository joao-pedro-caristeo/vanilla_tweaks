package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TrimExperienceHandler {
    @SubscribeEvent
    public static void xp(PlayerXpEvent.PickupXp event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !TrimRules.material(TrimMaterials.LAPIS)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.LAPIS);
        if (tier > 0) {
            var orb = event.getOrb();
            orb.setValue(Math.max(1, Math.round(orb.getValue() * (tier == 2 ? 1.20F : 1.10F))));
        }
    }
    private TrimExperienceHandler() {}
}
