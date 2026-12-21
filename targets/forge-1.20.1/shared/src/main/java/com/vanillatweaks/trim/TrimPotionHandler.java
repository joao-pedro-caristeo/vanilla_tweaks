package com.vanillatweaks.trim;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.armortrim.TrimMaterials;
import com.vanillatweaks.legacy.Events.MobEffectEvent;
public final class TrimPotionHandler {
    public static void applicable(MobEffectEvent.Applicable event) {
        if (!TrimPotionContext.active() || !(event.getEntity() instanceof ServerPlayer player)
                || event.getEffectInstance().getEffect().getCategory() != MobEffectCategory.BENEFICIAL
                || !TrimRules.material(TrimMaterials.AMETHYST)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.AMETHYST);
        if (tier > 0 && event.getEffectInstance().getDuration()>=0) ((com.vanillatweaks.mixin.MobEffectInstanceAccessor)event.getEffectInstance()).vt$duration(Math.max(1,Math.round(event.getEffectInstance().getDuration() * (tier == 2 ? 1.30F : 1.15F))));
    }
    private TrimPotionHandler() {}
}
