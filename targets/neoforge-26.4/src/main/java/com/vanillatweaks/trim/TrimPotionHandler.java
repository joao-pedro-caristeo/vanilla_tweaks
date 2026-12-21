package com.vanillatweaks.trim;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TrimPotionHandler {
    @SubscribeEvent public static void applicable(MobEffectEvent.Applicable event) {
        if (!TrimPotionContext.active() || !(event.getEntity() instanceof ServerPlayer player)
                || event.getEffectInstance().getEffect().value().getCategory() != MobEffectCategory.BENEFICIAL
                || !TrimRules.material(TrimMaterials.AMETHYST)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.AMETHYST);
        if (tier > 0) event.getEffectInstance().mapDuration(duration -> Math.max(1,
                Math.round(duration * (tier == 2 ? 1.30F : 1.15F))));
    }
    private TrimPotionHandler() {}
}
