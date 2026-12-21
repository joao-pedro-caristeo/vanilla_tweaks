package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.toolmode.ToolMode;
import com.vanillatweaks.toolmode.ToolModeHandler;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Temporarily supplies Fortune only while vanilla evaluates the block loot table. */
@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class TrimFortuneHandler {
    private record Pending(ItemStack tool, ItemEnchantments original, long tick) {}
    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void beforeBreak(net.neoforged.neoforge.event.level.block.BreakBlockEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) return;
        restore(player);
        var fortune = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        var silk = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SILK_TOUCH);
        ItemEnchantments original = tool.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        int base = original.getLevel(fortune);
        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(original);
        boolean changed = false;
        if (ServerConfig.UNIFIED_ENCHANTMENTS.get() && ServerConfig.ALLOW_FORTUNE_SILK_TOUCH.get()
                && base > 0 && original.getLevel(silk) > 0) {
            if (ToolModeHandler.mode(tool) == ToolMode.SILK_TOUCH) mutable.set(fortune, 0);
            else mutable.set(silk, 0);
            changed = true;
        }
        boolean both = base > 0 && original.getLevel(silk) > 0;
        if (base > 0 && TrimRules.material(TrimMaterials.EMERALD)
                && (!both || ToolModeHandler.mode(tool) == ToolMode.FORTUNE)) {
            int effective = ToolModeHandler.effectiveFortune(player, tool);
            if (effective != base) { mutable.set(fortune, effective); changed = true; }
        }
        if (!changed) return;
        tool.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
        PENDING.put(player.getUUID(), new Pending(tool, original, player.level().getGameTime()));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof ServerPlayer player) restore(player);
    }

    @SubscribeEvent
    public static void safetyRestore(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Pending pending = PENDING.get(player.getUUID());
            if (pending != null && player.level().getGameTime() > pending.tick) restore(player);
        }
    }

    private static void restore(ServerPlayer player) {
        Pending pending = PENDING.remove(player.getUUID());
        if (pending != null && !pending.tool.isEmpty()) pending.tool.set(DataComponents.ENCHANTMENTS, pending.original);
    }
    private TrimFortuneHandler() {}
}
