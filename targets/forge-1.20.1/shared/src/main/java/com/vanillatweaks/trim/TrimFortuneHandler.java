package com.vanillatweaks.trim;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.toolmode.ToolMode;
import com.vanillatweaks.toolmode.ToolModeHandler;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.TrimMaterials;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import java.util.LinkedHashMap;
import net.minecraft.world.item.enchantment.Enchantment;
import com.vanillatweaks.legacy.Events.BlockDropsEvent;
import com.vanillatweaks.legacy.Events.BlockEvent;
import com.vanillatweaks.legacy.Events.PlayerTickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Temporarily supplies Fortune only while vanilla evaluates the block loot table. */
public final class TrimFortuneHandler {
    private record Pending(ItemStack tool, Map<Enchantment,Integer> original, long tick) {}
    private static final Map<UUID, Pending> PENDING = new HashMap<>();

    public static void beforeBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        ItemStack tool = player.getMainHandItem();
        if (tool.isEmpty()) return;
        restore(player);
        var fortune = Enchantments.BLOCK_FORTUNE;
        var silk = Enchantments.SILK_TOUCH;
        Map<Enchantment,Integer> original = EnchantmentHelper.getEnchantments(tool);
        int base = original.getOrDefault(fortune,0);
        Map<Enchantment,Integer> mutable = new LinkedHashMap<>(original);
        boolean changed = false;
        if (ServerConfig.UNIFIED_ENCHANTMENTS.get() && ServerConfig.ALLOW_FORTUNE_SILK_TOUCH.get()
                && base > 0 && original.getOrDefault(silk,0) > 0) {
            if (ToolModeHandler.mode(tool) == ToolMode.SILK_TOUCH) mutable.put(fortune, 0);
            else mutable.put(silk, 0);
            changed = true;
        }
        boolean both = base > 0 && original.getOrDefault(silk,0) > 0;
        if (base > 0 && TrimRules.material(TrimMaterials.EMERALD)
                && (!both || ToolModeHandler.mode(tool) == ToolMode.FORTUNE)) {
            int effective = ToolModeHandler.effectiveFortune(player, tool);
            if (effective != base) { mutable.put(fortune, effective); changed = true; }
        }
        if (!changed) return;
        mutable.values().removeIf(level->level<=0);
        EnchantmentHelper.setEnchantments(mutable,tool);
        PENDING.put(player.getUUID(), new Pending(tool, original, player.level().getGameTime()));
    }

    public static void afterDrops(BlockDropsEvent event) {
        if (event.getBreaker() instanceof ServerPlayer player) restore(player);
    }

    public static void safetyRestore(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Pending pending = PENDING.get(player.getUUID());
            if (pending != null && player.level().getGameTime() > pending.tick) restore(player);
        }
    }

    private static void restore(ServerPlayer player) {
        Pending pending = PENDING.remove(player.getUUID());
        if (pending != null && !pending.tool.isEmpty()) EnchantmentHelper.setEnchantments(pending.original,pending.tool);
    }
    private TrimFortuneHandler() {}
}
