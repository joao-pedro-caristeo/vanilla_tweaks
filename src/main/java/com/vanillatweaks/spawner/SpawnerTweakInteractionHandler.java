package com.vanillatweaks.spawner;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Handles right-clicking a vanilla Mob Spawner with a Tweak item (apply a modifier) or with an
 * empty hand while sneaking (show a Spawner Tweaks summary). All state changes happen here,
 * server-side only; the client never decides whether an upgrade is valid.
 *
 * Applying a modifier follows a fixed, atomic order: identify spawner -> identify modifier ->
 * validate that the modifier has not saturated its own effective limit ->
 * compute the new state -> persist it -> consume the item -> play feedback. Any failed
 * validation returns before anything is mutated or consumed.
 */
@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class SpawnerTweakInteractionHandler {

    @SubscribeEvent
    public static void onRightClickSpawner(PlayerInteractEvent.RightClickBlock event) {
        if (!ServerConfig.SPAWNER_TWEAKS.get() || event.getLevel().isClientSide() || event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (!event.getLevel().getBlockState(event.getPos()).is(Blocks.SPAWNER)) return;
        if (!(event.getLevel().getBlockEntity(event.getPos()) instanceof SpawnerBlockEntity spawner)) return;

        Player player = event.getEntity();
        ServerLevel level = (ServerLevel) player.level();
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (held.isEmpty() && player.isShiftKeyDown()) {
            event.setCanceled(true);
            sendSummary(player, spawner);
            return;
        }

        SpawnerTweakModifier modifier = SpawnerTweakModifiers.BY_ITEM.get(held.getItem());
        if (modifier == null) return;

        event.setCanceled(true);
        applyModifier(level, spawner, player, held, modifier);
    }

    private static void applyModifier(ServerLevel level, SpawnerBlockEntity spawner, Player player, ItemStack held, SpawnerTweakModifier modifier) {
        SpawnerTweakData data = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);

        if (!SpawnerTweakEngine.canApply(data, modifier)) {
            reject(level, player, spawner.getBlockPos(), "spawner_tweaks.message.limit_reached");
            return;
        }

        SpawnerTweakData newData = data.withIncrement(modifier.id());

        spawner.setData(SpawnerTweakAttachments.SPAWNER_TWEAKS, newData);
        SpawnerTweakEngine.applyToBlockEntity(spawner, level, data, newData);

        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }

        playApplyFeedback(level, spawner.getBlockPos(), modifier);
    }

    private static void playApplyFeedback(ServerLevel level, BlockPos pos, SpawnerTweakModifier modifier) {
        level.playSound(null, pos, modifier.sound(), SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(modifier.particle(), pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 14, 0.3, 0.25, 0.3, 0.01);
    }

    private static void reject(ServerLevel level, Player player, BlockPos pos, String messageKey) {
        player.displayClientMessage(Component.translatable(messageKey), true);
        level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.6F, 1.0F);
        level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.9, pos.getZ() + 0.5, 4, 0.15, 0.1, 0.15, 0.005);
    }

    private static void sendSummary(Player player, SpawnerBlockEntity spawner) {
        SpawnerTweakData data = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        for (Component line : SpawnerTweakEngine.buildSummary(data)) {
            player.sendSystemMessage(line);
        }
    }

    private SpawnerTweakInteractionHandler() {}
}
