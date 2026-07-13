package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.mixin.ExperienceOrbAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.armortrim.TrimMaterials;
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
            ExperienceOrbAccessor orb = (ExperienceOrbAccessor) event.getOrb();
            orb.vanillatweaks$setValue(Math.max(1, Math.round(orb.vanillatweaks$getValue() * (tier == 2 ? 1.20F : 1.10F))));
        }
    }
    private TrimExperienceHandler() {}
}
