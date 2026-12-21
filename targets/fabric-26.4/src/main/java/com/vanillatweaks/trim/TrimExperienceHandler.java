package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import com.vanillatweaks.fabric.Events.PlayerXpEvent;

public final class TrimExperienceHandler {
    public static void xp(PlayerXpEvent.PickupXp event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !TrimRules.material(TrimMaterials.LAPIS)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.LAPIS);
        if (tier > 0) {
            var orb = event.getOrb();
            ((com.vanillatweaks.mixin.ExperienceOrbAccessor)orb).vanillatweaks$setValue(Math.max(1, Math.round(orb.getValue() * (tier == 2 ? 1.20F : 1.10F))));
        }
    }
    private TrimExperienceHandler() {}
}
