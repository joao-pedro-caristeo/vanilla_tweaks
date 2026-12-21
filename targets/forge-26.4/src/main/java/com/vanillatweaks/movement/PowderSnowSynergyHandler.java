package com.vanillatweaks.movement;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;


import net.minecraftforge.event.TickEvent.PlayerTickEvent;

public final class PowderSnowSynergyHandler {
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.player();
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
