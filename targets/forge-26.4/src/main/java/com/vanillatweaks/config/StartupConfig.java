package com.vanillatweaks.config;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * Values here gate decisions that NeoForge only lets a mod make once, during the very early
 * "STARTUP" config stage (before items are registered/frozen). Unlike {@link ServerConfig},
 * which is read live on every relevant action, these flags are baked in at game boot and require
 * a full restart of the client/server to change.
 */
public final class StartupConfig {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    /**
     * When true, Netherite Pickaxe/Axe/Shovel/Hoe mine at the same base speed as their Gold
     * equivalents (12.0, vs Netherite's vanilla 9.0). This only swaps the base mining-speed value
     * used by the vanilla destroy-speed formula; it does not change durability, attack damage,
     * attack speed, enchantability, fire resistance, or the tool's mining level/tier - Netherite
     * tools keep mining every block they normally can. Efficiency, Haste, Mining Fatigue, the
     * Beacon's haste effect and submerged/airborne mining penalties all keep working normally on
     * top of this base value, exactly as they do for a real Gold tool.
     */
    public static final ForgeConfigSpec.BooleanValue NETHERITE_GOLD_MINING_SPEED = B.comment(
            "Netherite Pickaxe/Axe/Shovel/Hoe mine at Gold's base speed (12.0 instead of 9.0).",
            "Only the base mining speed changes: durability, attack damage/speed, enchantability,",
            "fire resistance and mining level/tier stay Netherite's. Requires a restart to change.")
            .define("netheriteToolsUseGoldMiningSpeed", true);

    public static final ForgeConfigSpec SPEC = B.build();

    private StartupConfig() {}
}
