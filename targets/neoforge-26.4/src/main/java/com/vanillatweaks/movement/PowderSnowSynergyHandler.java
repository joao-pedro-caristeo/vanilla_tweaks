package com.vanillatweaks.movement;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class PowderSnowSynergyHandler {
    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!ServerConfig.JUMP_BOOST_POWDER_SNOW.get() || !player.level().getBlockState(player.blockPosition()).is(Blocks.POWDER_SNOW)) return;
        var jump = player.getEffect(MobEffects.JUMP_BOOST);
        if (jump != null && player.getDeltaMovement().y > 0) {
            double scale = jump.getAmplifier() >= 1 ? 2 : 1;
            player.setDeltaMovement(player.getDeltaMovement().add(0, ServerConfig.JUMP_BOOST_VERTICAL_BONUS.get() * scale, 0));
            player.needsSync = true;
        }
    }
    private PowderSnowSynergyHandler() {}
}
