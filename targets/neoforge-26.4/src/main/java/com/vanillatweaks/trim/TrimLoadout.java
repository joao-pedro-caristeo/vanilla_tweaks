package com.vanillatweaks.trim;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimPattern;

import java.util.HashMap;
import java.util.Map;

/** Immutable count of independently equipped vanilla trim patterns and materials. */
public record TrimLoadout(Map<ResourceKey<TrimPattern>, Integer> patterns,
                          Map<ResourceKey<TrimMaterial>, Integer> materials) {
    public static final TrimLoadout EMPTY = new TrimLoadout(Map.of(), Map.of());

    public static TrimLoadout of(Player player) {
        Map<ResourceKey<TrimPattern>, Integer> patterns = new HashMap<>();
        Map<ResourceKey<TrimMaterial>, Integer> materials = new HashMap<>();
        for (ItemStack armor : java.util.List.of(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD), player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST), player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS), player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET))) {
            var trim = armor.get(DataComponents.TRIM);
            if (trim == null) continue;
            trim.pattern().unwrapKey().ifPresent(key -> patterns.merge(key, 1, Integer::sum));
            trim.material().unwrapKey().ifPresent(key -> materials.merge(key, 1, Integer::sum));
        }
        return new TrimLoadout(Map.copyOf(patterns), Map.copyOf(materials));
    }

    public int patternCount(ResourceKey<TrimPattern> key) { return patterns.getOrDefault(key, 0); }
    public int materialCount(ResourceKey<TrimMaterial> key) { return materials.getOrDefault(key, 0); }
    public int patternTier(ResourceKey<TrimPattern> key) { return tier(patternCount(key)); }
    public int materialTier(ResourceKey<TrimMaterial> key) { return tier(materialCount(key)); }
    public static int tier(int pieces) { return pieces >= 4 ? 2 : pieces >= 2 ? 1 : 0; }
}
