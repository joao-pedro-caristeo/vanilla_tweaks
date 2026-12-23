package com.vanillatweaks.config;
import net.minecraftforge.common.ForgeConfigSpec;
import com.vanillatweaks.toolmode.ToolMode;
import java.util.List;
public final class ServerConfig {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec.BooleanValue BEACON_TINTED_GLASS = flag("beaconTintedGlassEnabled");
    public static final ForgeConfigSpec.BooleanValue HASTE_INSTANT_MINE = flag("hasteInstantMineEnabled");
    public static final ForgeConfigSpec.BooleanValue HEAVY_MINING_STRENGTH = flag("heavyMiningStrengthEnabled");
    public static final ForgeConfigSpec.BooleanValue FIRE_RESISTANCE_MINING = flag("fireResistanceMiningEnabled");
    public static final ForgeConfigSpec.BooleanValue WATER_BREATHING_MINING = flag("waterBreathingMiningEnabled");
    public static final ForgeConfigSpec.BooleanValue CONDUIT_MINING = flag("conduitMiningEnabled");
    public static final ForgeConfigSpec.BooleanValue SLOW_FALLING_ELYTRA = flag("slowFallingElytraEnabled");
    public static final ForgeConfigSpec.BooleanValue JUMP_BOOST_POWDER_SNOW = flag("jumpBoostPowderSnowEnabled");
    public static final ForgeConfigSpec.BooleanValue FIRE_RESISTANCE_MAGMA = flag("fireResistanceMagmaEnabled");
    public static final ForgeConfigSpec.BooleanValue FEATHER_FALLING_BERRY_BUSH = flag("featherFallingBerryBushEnabled");
    public static final ForgeConfigSpec.BooleanValue FROST_WALKER_POWDER_SNOW = flag("frostWalkerPowderSnowEnabled");
    public static final ForgeConfigSpec.BooleanValue SILK_TOUCH_GLASS_MINING = flag("silkTouchGlassMiningEnabled");
    public static final ForgeConfigSpec.BooleanValue DURABILITY_WARNING = flag("durabilityWarningEnabled");
    public static final ForgeConfigSpec.BooleanValue STRENGTH_AXE_RECOVERY = flag("strengthAxeRecoveryEnabled");
    public static final ForgeConfigSpec.BooleanValue STRENGTH_SHIELD_RECOVERY = flag("strengthShieldRecoveryEnabled");
    public static final ForgeConfigSpec.BooleanValue DOUBLE_DOORS = flag("doubleDoorsEnabled");
    public static final ForgeConfigSpec.BooleanValue DOUBLE_TRAPDOORS = flag("doubleTrapdoorsEnabled");
    public static final ForgeConfigSpec.BooleanValue DOUBLE_FENCE_GATES = flag("doubleFenceGatesEnabled");
    public static final ForgeConfigSpec.BooleanValue DIRECTIONAL_BEACON = flag("directionalBeaconEnabled");
    public static final ForgeConfigSpec.BooleanValue INVENTORY_TOTEM = flag("inventoryTotemEnabled");
    /** A Totem of Undying occupies 16 of a Bundle's 64 capacity units, so an empty Bundle holds up to 4. */
    public static final ForgeConfigSpec.BooleanValue BUNDLE_TOTEM_STORAGE = flag("bundleTotemStorageEnabled");
    public static final ForgeConfigSpec.BooleanValue FEATHER_FALLING_PROTECTS_FARMLAND = flag("featherFallingProtectsFarmlandEnabled");
    public static final ForgeConfigSpec.BooleanValue SILK_TOUCH_SPAWNERS = flag("silkTouchSpawnersEnabled");
    public static final ForgeConfigSpec.BooleanValue VILLAGER_TRADE_CYCLING = flag("villagerTradeCyclingEnabled");
    public static final ForgeConfigSpec.BooleanValue ARMOR_TRIM_SYNERGIES = flag("armorTrimSynergiesEnabled");
    public static final ForgeConfigSpec.BooleanValue PATTERN_SYNERGIES = flag("patternSynergiesEnabled");
    public static final ForgeConfigSpec.BooleanValue MATERIAL_SYNERGIES = flag("materialSynergiesEnabled");
    public static final ForgeConfigSpec.BooleanValue SPIRE_SYNERGY = flag("spireSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue EYE_SYNERGY = flag("eyeSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue SNOUT_SYNERGY = flag("snoutSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue RIB_SYNERGY = flag("ribSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue VEX_SYNERGY = flag("vexSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue WARD_SYNERGY = flag("wardSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue TIDE_SYNERGY = flag("tideSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue WILD_SYNERGY = flag("wildSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue COAST_SYNERGY = flag("coastSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue DUNE_SYNERGY = flag("duneSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue SENTRY_SYNERGY = flag("sentrySynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue WAYFINDER_SYNERGY = flag("wayfinderSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue SHAPER_SYNERGY = flag("shaperSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue SILENCE_SYNERGY = flag("silenceSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue RAISER_SYNERGY = flag("raiserSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue HOST_SYNERGY = flag("hostSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue FLOW_SYNERGY = flag("flowSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue BOLT_SYNERGY = flag("boltSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue REDSTONE_MATERIAL_SYNERGY = flag("redstoneMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue IRON_MATERIAL_SYNERGY = flag("ironMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue COPPER_MATERIAL_SYNERGY = flag("copperMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue GOLD_MATERIAL_SYNERGY = flag("goldMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue LAPIS_MATERIAL_SYNERGY = flag("lapisMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue EMERALD_MATERIAL_SYNERGY = flag("emeraldMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue DIAMOND_MATERIAL_SYNERGY = flag("diamondMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue NETHERITE_MATERIAL_SYNERGY = flag("netheriteMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue AMETHYST_MATERIAL_SYNERGY = flag("amethystMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue QUARTZ_MATERIAL_SYNERGY = flag("quartzMaterialSynergyEnabled");
    public static final ForgeConfigSpec.BooleanValue UNIFIED_ENCHANTMENTS = flag("unifiedEnchantmentsEnabled");
    public static final ForgeConfigSpec.BooleanValue ALLOW_COMBINED_PROTECTIONS = flag("allowCombinedProtections");
    public static final ForgeConfigSpec.BooleanValue ALLOW_COMBINED_WEAPON_DAMAGE = flag("allowCombinedWeaponDamageEnchantments");
    public static final ForgeConfigSpec.BooleanValue ALLOW_INFINITY_WITH_MENDING = flag("allowInfinityWithMending");
    public static final ForgeConfigSpec.BooleanValue ALLOW_INFINITY_SPECIAL_ARROWS = flag("allowInfinityWithSpecialArrows");
    public static final ForgeConfigSpec.BooleanValue ALLOW_MULTISHOT_PIERCING = flag("allowMultishotWithPiercing");
    public static final ForgeConfigSpec.BooleanValue ALLOW_LOYALTY_RIPTIDE = flag("allowLoyaltyWithRiptide");
    public static final ForgeConfigSpec.BooleanValue ALLOW_CHANNELING_RIPTIDE = flag("allowChannelingWithRiptide");
    public static final ForgeConfigSpec.BooleanValue ALLOW_DENSITY_BREACH = flag("allowDensityWithBreach");
    public static final ForgeConfigSpec.BooleanValue ALLOW_FORTUNE_SILK_TOUCH = flag("allowFortuneWithSilkTouch");
    public static final ForgeConfigSpec.BooleanValue ALLOW_DEPTH_FROST_WALKER = flag("allowDepthStriderWithFrostWalker");
    public static final ForgeConfigSpec.BooleanValue ALLOW_SWORD_ENCHANTMENTS_AXES = flag("allowSwordEnchantmentsOnAxes");
    public static final ForgeConfigSpec.BooleanValue ALLOW_LOOTING_AXES = flag("allowLootingOnAxes");
    public static final ForgeConfigSpec.BooleanValue ALLOW_COMBAT_TRIDENTS = flag("allowCombatEnchantmentsOnTridents");
    public static final ForgeConfigSpec.BooleanValue ALLOW_COMBAT_MACES = flag("allowCombatEnchantmentsOnMaces");
    public static final ForgeConfigSpec.BooleanValue ALLOW_THORNS_SHIELD = flag("allowThornsOnShield");
    public static final ForgeConfigSpec.BooleanValue ALLOW_PROTECTION_ELYTRA = flag("allowProtectionOnElytra");
    public static final ForgeConfigSpec.BooleanValue ALLOW_FEATHER_FALLING_ELYTRA = flag("allowFeatherFallingOnElytra");
    public static final ForgeConfigSpec.BooleanValue ALLOW_INFINITY_CROSSBOW = flag("allowInfinityOnCrossbow");
    public static final ForgeConfigSpec.BooleanValue ALLOW_POWER_CROSSBOW = flag("allowPowerOnCrossbow");
    public static final ForgeConfigSpec.BooleanValue ALLOW_FLAME_CROSSBOW = flag("allowFlameOnCrossbow");
    public static final ForgeConfigSpec.BooleanValue REMOVE_ANVIL_TOO_EXPENSIVE = flag("removeAnvilTooExpensiveLimit");
    public static final ForgeConfigSpec.IntValue MAXIMUM_ANVIL_COST = B.defineInRange("maximumAnvilCost", 100, 40, 10000);
    public static final ForgeConfigSpec.EnumValue<ToolMode> DEFAULT_SILK_FORTUNE_MODE = B.defineEnum(
            "defaultSilkFortuneMode", ToolMode.SILK_TOUCH);
    public static final ForgeConfigSpec.BooleanValue AUTO_TOOL_SWAP = flag("autoToolSwapEnabled");
    public static final ForgeConfigSpec.BooleanValue AUTO_TOOL_INVENTORY_MODE = flag("autoToolSwapInventoryModeEnabled");
    public static final ForgeConfigSpec.IntValue AUTO_TOOL_MINIMUM_DURABILITY = B.defineInRange("autoToolMinimumDurabilityPercent", 5, 0, 99);
    public static final ForgeConfigSpec.BooleanValue AUTO_WEAPON_SWAP = B.define("autoWeaponSwapEnabled", false);
    public static final ForgeConfigSpec.BooleanValue ALLOW_DOWNWARD_BEACON_REDIRECT = B.define("allowDownwardBeaconRedirect", true);
    public static final ForgeConfigSpec.DoubleValue OBSIDIAN_HASTE_MULTIPLIER = number("obsidianHasteMultiplier", 1.25, 1, 10);
    public static final ForgeConfigSpec.DoubleValue HEAVY_STRENGTH_MULTIPLIER = number("heavyStrengthMultiplier", 2, 1, 10);
    public static final ForgeConfigSpec.DoubleValue ELYTRA_DAMAGE_MULTIPLIER = number("elytraSlowFallingDamageMultiplier", .5, 0, 1);
    public static final ForgeConfigSpec.DoubleValue JUMP_BOOST_VERTICAL_BONUS = number("jumpBoostPowderSnowVerticalBonus", .045, 0, .5);
    public static final ForgeConfigSpec.DoubleValue DURABILITY_WARNING_THRESHOLD = number("durabilityWarningThreshold", .10, .01, .50);
    public static final ForgeConfigSpec.DoubleValue STRENGTH_AXE_ATTACK_SPEED_BONUS = number("strengthAxeAttackSpeedBonus", .10, 0, 1);
    public static final ForgeConfigSpec.IntValue STRENGTH_SHIELD_DISABLE_TICKS = B.defineInRange("strengthShieldDisableTicks", 80, 1, 100);
    public static final ForgeConfigSpec.IntValue MAXIMUM_BEACON_BEAM_DISTANCE = B.defineInRange("maximumBeaconBeamDistance", 256, 16, 2048);
    public static final ForgeConfigSpec.IntValue MAXIMUM_BEACON_REDIRECTS = B.defineInRange("maximumBeaconRedirects", 8, 0, 64);

    // --- Mount Improvements -----------------------------------------------------------------
    public static final ForgeConfigSpec.BooleanValue MOUNT_IMPROVEMENTS = flag("mountImprovementsEnabled");
    public static final ForgeConfigSpec.BooleanValue HAPPY_GHAST_HORN = flag("happyGhastHornEnabled");
    public static final ForgeConfigSpec.BooleanValue HAPPY_GHAST_SPEED = flag("happyGhastDoubleSpeedEnabled");
    public static final ForgeConfigSpec.BooleanValue TAMED_ANIMAL_HORN_GLOW = flag("tamedAnimalHornGlowEnabled");
    public static final ForgeConfigSpec.IntValue TAMED_ANIMAL_HORN_RANGE = intRange("tamedAnimalHornRangeBlocks", 128, 16, 256);
    public static final ForgeConfigSpec.IntValue TAMED_ANIMAL_HORN_GLOW_TICKS = intRange("tamedAnimalHornGlowTicks", 100, 20, 1200);
    public static final ForgeConfigSpec.BooleanValue MOUNTED_HORSE_LEAF_PASSING = flag("mountedHorseLeafPassingEnabled");
    public static final ForgeConfigSpec.BooleanValue HORSE_RIDER_FROST_WALKER = flag("horseRiderFrostWalkerEnabled");
    public static final ForgeConfigSpec.BooleanValue HORSE_ENDER_PEARL_TELEPORT = flag("horseEnderPearlTeleportEnabled");
    public static final ForgeConfigSpec.BooleanValue HORSE_DOUBLE_RIDING = flag("horseDoubleRidingEnabled");
    public static final ForgeConfigSpec.BooleanValue HORSE_ARMOR_ENCHANTMENTS = flag("horseArmorEnchantmentsEnabled");

    // --- Grindstone Disenchanting --------------------------------------------------------------
    public static final ForgeConfigSpec.BooleanValue GRINDSTONE_DISENCHANTING = flag("grindstoneDisenchantingEnabled");

    // --- World Evolution ---------------------------------------------------------------------
    // Percentages below are stored as fractions: 0.10 means ten percentage points.
    public static final ForgeConfigSpec.BooleanValue WORLD_EVOLUTION = B.comment(
            "Gradually strengthens hostile mobs as the shared world progresses.")
            .define("worldEvolutionEnabled", true);
    public static final ForgeConfigSpec.IntValue EVOLUTION_MAX_TIME_DAYS = B.comment(
            "World days needed to reach the full time contribution. Uses dayTime, not player play time.")
            .defineInRange("worldEvolutionMaximumTimeDays", 250, 1, 100000);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_TIME_MAX = B.comment(
            "Maximum progression contributed by world time.")
            .defineInRange("worldEvolutionTimeMaximum", .50, 0.0, 1.0);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_NETHER = evolutionPercent("worldEvolutionNetherBonus", .05, "First global visit to the Nether.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_END = evolutionPercent("worldEvolutionEndBonus", .10, "First global visit to the End.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_WITHER = evolutionPercent("worldEvolutionWitherBonus", .10, "First Wither defeat.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_DRAGON = evolutionPercent("worldEvolutionDragonBonus", .15, "First Ender Dragon defeat.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_ANCIENT_CITY = evolutionPercent("worldEvolutionAncientCityBonus", .03, "First Ancient City entered.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_MAX_RAID = evolutionPercent("worldEvolutionMaximumRaidBonus", .02, "First level-five raid victory.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_MONUMENT = evolutionPercent("worldEvolutionOceanMonumentBonus", .02, "First monument cleared of its three Elder Guardians.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_MANSION = evolutionPercent("worldEvolutionWoodlandMansionBonus", .01, "First Woodland Mansion entered.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_TRIAL_CHAMBER = evolutionPercent("worldEvolutionTrialChamberBonus", .02, "First Trial Chamber vault opened.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_MAX_HEALTH = evolutionAttribute("worldEvolutionMaximumHealthBonus", 1.00, "Maximum-health bonus at full progression.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_ATTACK_DAMAGE = evolutionAttribute("worldEvolutionAttackDamageBonus", .50, "Attack-damage bonus at full progression.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_MOVEMENT_SPEED = evolutionAttribute("worldEvolutionMovementSpeedBonus", .30, "Movement-speed bonus at full progression.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_KNOCKBACK_RESISTANCE = evolutionAttribute("worldEvolutionKnockbackResistanceBonus", .15, "Knockback-resistance bonus at full progression.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_FOLLOW_RANGE = evolutionAttribute("worldEvolutionFollowRangeBonus", .20, "Follow-range bonus at full progression.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_ARMOR = evolutionAttribute("worldEvolutionArmorBonus", .10, "Armor bonus at full progression.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_ATTACK_KNOCKBACK = evolutionAttribute("worldEvolutionAttackKnockbackBonus", .10, "Attack-knockback bonus at full progression.");
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_LOCAL_DIFFICULTY = B.comment(
            "Maximum extra multiplier contributed by vanilla local difficulty. 0.10 means at most 10% more of this mod's bonus.")
            .defineInRange("worldEvolutionLocalDifficultyInfluence", .10, 0.0, .10);
    public static final ForgeConfigSpec.BooleanValue EVOLUTION_RARE_EVENTS = B.comment(
            "Allows small additive increases to compatible vanilla rare outcomes.")
            .define("worldEvolutionRareEventsEnabled", true);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_SPIDER_JOCKEY = rarePercent("worldEvolutionSpiderJockeyMaximumBonus", .03);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_CHICKEN_JOCKEY = rarePercent("worldEvolutionChickenJockeyMaximumBonus", .03);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_SKELETON_TRAP = rarePercent("worldEvolutionSkeletonHorseTrapMaximumBonus", .02);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_SPIDER_EFFECT = rarePercent("worldEvolutionSpiderEffectMaximumBonus", .05);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_SPIDER_INVISIBLE = rarePercent("worldEvolutionSpiderInvisibleMaximumBonus", .03);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_ARMOR_CHANCE = rarePercent("worldEvolutionMobArmorMaximumBonus", .08);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_ENCHANTED_EQUIPMENT = rarePercent("worldEvolutionEnchantedEquipmentMaximumBonus", .06);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_BETTER_MATERIAL = rarePercent("worldEvolutionBetterEquipmentMaterialMaximumBonus", .05);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_WITHER_SKELETON_SHARPNESS = rarePercent(
            "worldEvolutionWitherSkeletonSharpnessMaximumChance", .10);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_WITHER_SKELETON_IRON_SWORD = rarePercent(
            "worldEvolutionWitherSkeletonIronSwordMaximumChance", .05);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_WITHER_SKELETON_FIRE_ASPECT = B.comment(
            "Conditional chance that an evolution-granted Wither Skeleton Iron Sword also receives Fire Aspect I.")
            .defineInRange("worldEvolutionWitherSkeletonIronSwordFireAspectChance", .012, 0.0, .10);
    public static final ForgeConfigSpec.DoubleValue EVOLUTION_ZOMBIE_LEADER = rarePercent(
            "worldEvolutionZombieLeaderMaximumAdditionalChance", .05);
    public static final ForgeConfigSpec.BooleanValue EVOLUTION_APPLY_BOSSES = B.comment(
            "Applies attribute scaling to Withers and Ender Dragons. Disabled to preserve vanilla boss balance.")
            .define("worldEvolutionApplyToBosses", false);
    public static final ForgeConfigSpec.BooleanValue EVOLUTION_AGGRESSIVE_NEUTRALS = B.comment(
            "Also scales otherwise-neutral mobs while they have an attack target.")
            .define("worldEvolutionApplyToAggressiveNeutralMobs", false);
    public static final ForgeConfigSpec.BooleanValue EVOLUTION_MILESTONE_MESSAGE = B.comment(
            "Sends one discreet translated message when a global milestone is first completed.")
            .define("worldEvolutionMilestoneMessages", false);
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EVOLUTION_EXCLUDED_ENTITIES = B.comment(
            "Entity IDs never scaled, for example minecraft:creeper.")
            .defineListAllowEmpty("worldEvolutionExcludedEntities", List.of(), ServerConfig::validEntityId);
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EVOLUTION_INCLUDED_ENTITIES = B.comment(
            "Additional mob entity IDs to scale even when they are not in the monster category.")
            .defineListAllowEmpty("worldEvolutionIncludedEntities", List.of(), ServerConfig::validEntityId);

    public static final ForgeConfigSpec SPEC = B.build();
    private static ForgeConfigSpec.BooleanValue flag(String n) { return B.define(n, true); }
    private static ForgeConfigSpec.DoubleValue number(String n,double v,double min,double max) { return B.defineInRange(n,v,min,max); }
    private static ForgeConfigSpec.IntValue intRange(String n,int v,int min,int max) { return B.defineInRange(n,v,min,max); }
    private static ForgeConfigSpec.DoubleValue evolutionPercent(String n, double v, String comment) {
        return B.comment(comment).defineInRange(n, v, 0.0, 1.0);
    }
    private static ForgeConfigSpec.DoubleValue evolutionAttribute(String n, double v, String comment) {
        return B.comment(comment).defineInRange(n, v, 0.0, 4.0);
    }
    private static ForgeConfigSpec.DoubleValue rarePercent(String n, double v) {
        return B.comment("Maximum additive chance at full world progression.").defineInRange(n, v, 0.0, .10);
    }
    private static boolean validEntityId(Object value) {
        return value instanceof String id && id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }
    private ServerConfig() {}
}
