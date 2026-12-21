package com.vanillatweaks.effects;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import com.vanillatweaks.legacy.Events.PlayerTickEvent;

public final class StrengthAxeSynergyHandler {
    private static final ResourceLocation MODIFIER_ID = new ResourceLocation(VanillaTweaks.MOD_ID, "strength_axe_attack_recovery");

    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        var attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeed == null) return;

        var strength = player.getEffect(MobEffects.DAMAGE_BOOST);
        boolean active = ServerConfig.STRENGTH_AXE_RECOVERY.get()
                && player.getMainHandItem().is(ItemTags.AXES)
                && strength != null && strength.getAmplifier() >= 1;

        if (active && attackSpeed.getModifier(com.vanillatweaks.legacy.Attributes1201.key(MODIFIER_ID)) == null) {
            attackSpeed.addTransientModifier(com.vanillatweaks.legacy.Attributes1201.modifier(
                    MODIFIER_ID,
                    ServerConfig.STRENGTH_AXE_ATTACK_SPEED_BONUS.get(),
                    AttributeModifier.Operation.MULTIPLY_TOTAL));
        } else if (!active && attackSpeed.getModifier(com.vanillatweaks.legacy.Attributes1201.key(MODIFIER_ID)) != null) {
            attackSpeed.removeModifier(com.vanillatweaks.legacy.Attributes1201.key(MODIFIER_ID));
        }
    }

    private StrengthAxeSynergyHandler() {}
}
