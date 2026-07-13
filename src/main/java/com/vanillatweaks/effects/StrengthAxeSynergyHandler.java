package com.vanillatweaks.effects;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class StrengthAxeSynergyHandler {
    private static final ResourceLocation MODIFIER_ID = ResourceLocation.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "strength_axe_attack_recovery");

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        var attackSpeed = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attackSpeed == null) return;

        var strength = player.getEffect(MobEffects.DAMAGE_BOOST);
        boolean active = ServerConfig.STRENGTH_AXE_RECOVERY.get()
                && player.getMainHandItem().is(ItemTags.AXES)
                && strength != null && strength.getAmplifier() >= 1;

        if (active && !attackSpeed.hasModifier(MODIFIER_ID)) {
            attackSpeed.addTransientModifier(new AttributeModifier(
                    MODIFIER_ID,
                    ServerConfig.STRENGTH_AXE_ATTACK_SPEED_BONUS.get(),
                    AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        } else if (!active && attackSpeed.hasModifier(MODIFIER_ID)) {
            attackSpeed.removeModifier(MODIFIER_ID);
        }
    }

    private StrengthAxeSynergyHandler() {}
}
