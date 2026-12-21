package com.vanillatweaks.trim;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.equipment.trim.TrimMaterial;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.equipment.trim.TrimPattern;
import net.minecraft.world.item.equipment.trim.TrimPatterns;

public final class TrimRules {
    public static boolean patterns() { return ServerConfig.ARMOR_TRIM_SYNERGIES.get() && ServerConfig.PATTERN_SYNERGIES.get(); }
    public static boolean materials() { return ServerConfig.ARMOR_TRIM_SYNERGIES.get() && ServerConfig.MATERIAL_SYNERGIES.get(); }

    public static boolean pattern(ResourceKey<TrimPattern> key) {
        if (!patterns()) return false;
        if (key == TrimPatterns.SPIRE) return ServerConfig.SPIRE_SYNERGY.get();
        if (key == TrimPatterns.EYE) return ServerConfig.EYE_SYNERGY.get();
        if (key == TrimPatterns.SNOUT) return ServerConfig.SNOUT_SYNERGY.get();
        if (key == TrimPatterns.RIB) return ServerConfig.RIB_SYNERGY.get();
        if (key == TrimPatterns.VEX) return ServerConfig.VEX_SYNERGY.get();
        if (key == TrimPatterns.WARD) return ServerConfig.WARD_SYNERGY.get();
        if (key == TrimPatterns.TIDE) return ServerConfig.TIDE_SYNERGY.get();
        if (key == TrimPatterns.WILD) return ServerConfig.WILD_SYNERGY.get();
        if (key == TrimPatterns.COAST) return ServerConfig.COAST_SYNERGY.get();
        if (key == TrimPatterns.DUNE) return ServerConfig.DUNE_SYNERGY.get();
        if (key == TrimPatterns.SENTRY) return ServerConfig.SENTRY_SYNERGY.get();
        if (key == TrimPatterns.WAYFINDER) return ServerConfig.WAYFINDER_SYNERGY.get();
        if (key == TrimPatterns.SHAPER) return ServerConfig.SHAPER_SYNERGY.get();
        if (key == TrimPatterns.SILENCE) return ServerConfig.SILENCE_SYNERGY.get();
        if (key == TrimPatterns.RAISER) return ServerConfig.RAISER_SYNERGY.get();
        if (key == TrimPatterns.HOST) return ServerConfig.HOST_SYNERGY.get();
        if (key == TrimPatterns.FLOW) return ServerConfig.FLOW_SYNERGY.get();
        if (key == TrimPatterns.BOLT) return ServerConfig.BOLT_SYNERGY.get();
        return false;
    }

    public static boolean material(ResourceKey<TrimMaterial> key) {
        if (!materials()) return false;
        if (key == TrimMaterials.REDSTONE) return ServerConfig.REDSTONE_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.IRON) return ServerConfig.IRON_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.COPPER) return ServerConfig.COPPER_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.GOLD) return ServerConfig.GOLD_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.LAPIS) return ServerConfig.LAPIS_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.EMERALD) return ServerConfig.EMERALD_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.DIAMOND) return ServerConfig.DIAMOND_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.NETHERITE) return ServerConfig.NETHERITE_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.AMETHYST) return ServerConfig.AMETHYST_MATERIAL_SYNERGY.get();
        if (key == TrimMaterials.QUARTZ) return ServerConfig.QUARTZ_MATERIAL_SYNERGY.get();
        return false;
    }
    private TrimRules() {}
}
