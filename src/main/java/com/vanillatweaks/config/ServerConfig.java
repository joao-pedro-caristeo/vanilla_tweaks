package com.vanillatweaks.config;
import net.neoforged.neoforge.common.ModConfigSpec;
import com.vanillatweaks.toolmode.ToolMode;
import java.util.List;
public final class ServerConfig {
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    public static final ModConfigSpec.BooleanValue BEACON_TINTED_GLASS = flag("beaconTintedGlassEnabled");
    public static final ModConfigSpec.BooleanValue HASTE_INSTANT_MINE = flag("hasteInstantMineEnabled");
    public static final ModConfigSpec.BooleanValue HEAVY_MINING_STRENGTH = flag("heavyMiningStrengthEnabled");
    public static final ModConfigSpec.BooleanValue FIRE_RESISTANCE_MINING = flag("fireResistanceMiningEnabled");
    public static final ModConfigSpec.BooleanValue WATER_BREATHING_MINING = flag("waterBreathingMiningEnabled");
    public static final ModConfigSpec.BooleanValue CONDUIT_MINING = flag("conduitMiningEnabled");
    public static final ModConfigSpec.BooleanValue SLOW_FALLING_ELYTRA = flag("slowFallingElytraEnabled");
    public static final ModConfigSpec.BooleanValue JUMP_BOOST_POWDER_SNOW = flag("jumpBoostPowderSnowEnabled");
    public static final ModConfigSpec.BooleanValue FIRE_RESISTANCE_MAGMA = flag("fireResistanceMagmaEnabled");
    public static final ModConfigSpec.BooleanValue FEATHER_FALLING_BERRY_BUSH = flag("featherFallingBerryBushEnabled");
    public static final ModConfigSpec.BooleanValue FROST_WALKER_POWDER_SNOW = flag("frostWalkerPowderSnowEnabled");
    public static final ModConfigSpec.BooleanValue SILK_TOUCH_GLASS_MINING = flag("silkTouchGlassMiningEnabled");
    public static final ModConfigSpec.BooleanValue DURABILITY_WARNING = flag("durabilityWarningEnabled");
    public static final ModConfigSpec.BooleanValue STRENGTH_AXE_RECOVERY = flag("strengthAxeRecoveryEnabled");
    public static final ModConfigSpec.BooleanValue STRENGTH_SHIELD_RECOVERY = flag("strengthShieldRecoveryEnabled");
    public static final ModConfigSpec.BooleanValue DOUBLE_DOORS = flag("doubleDoorsEnabled");
    public static final ModConfigSpec.BooleanValue DOUBLE_TRAPDOORS = flag("doubleTrapdoorsEnabled");
    public static final ModConfigSpec.BooleanValue DOUBLE_FENCE_GATES = flag("doubleFenceGatesEnabled");
    public static final ModConfigSpec.BooleanValue DIRECTIONAL_BEACON = flag("directionalBeaconEnabled");
    public static final ModConfigSpec.BooleanValue INVENTORY_TOTEM = flag("inventoryTotemEnabled");
    /** A Totem of Undying occupies 16 of a Bundle's 64 capacity units, so an empty Bundle holds up to 4. */
    public static final ModConfigSpec.BooleanValue BUNDLE_TOTEM_STORAGE = flag("bundleTotemStorageEnabled");
    public static final ModConfigSpec.BooleanValue FEATHER_FALLING_PROTECTS_FARMLAND = flag("featherFallingProtectsFarmlandEnabled");
    public static final ModConfigSpec.BooleanValue SILK_TOUCH_SPAWNERS = flag("silkTouchSpawnersEnabled");
    public static final ModConfigSpec.BooleanValue VILLAGER_TRADE_CYCLING = flag("villagerTradeCyclingEnabled");
    public static final ModConfigSpec.BooleanValue ARMOR_TRIM_SYNERGIES = flag("armorTrimSynergiesEnabled");
    public static final ModConfigSpec.BooleanValue PATTERN_SYNERGIES = flag("patternSynergiesEnabled");
    public static final ModConfigSpec.BooleanValue MATERIAL_SYNERGIES = flag("materialSynergiesEnabled");
    public static final ModConfigSpec.BooleanValue SPIRE_SYNERGY = flag("spireSynergyEnabled");
    public static final ModConfigSpec.BooleanValue EYE_SYNERGY = flag("eyeSynergyEnabled");
    public static final ModConfigSpec.BooleanValue SNOUT_SYNERGY = flag("snoutSynergyEnabled");
    public static final ModConfigSpec.BooleanValue RIB_SYNERGY = flag("ribSynergyEnabled");
    public static final ModConfigSpec.BooleanValue VEX_SYNERGY = flag("vexSynergyEnabled");
    public static final ModConfigSpec.BooleanValue WARD_SYNERGY = flag("wardSynergyEnabled");
    public static final ModConfigSpec.BooleanValue TIDE_SYNERGY = flag("tideSynergyEnabled");
    public static final ModConfigSpec.BooleanValue WILD_SYNERGY = flag("wildSynergyEnabled");
    public static final ModConfigSpec.BooleanValue COAST_SYNERGY = flag("coastSynergyEnabled");
    public static final ModConfigSpec.BooleanValue DUNE_SYNERGY = flag("duneSynergyEnabled");
    public static final ModConfigSpec.BooleanValue SENTRY_SYNERGY = flag("sentrySynergyEnabled");
    public static final ModConfigSpec.BooleanValue WAYFINDER_SYNERGY = flag("wayfinderSynergyEnabled");
    public static final ModConfigSpec.BooleanValue SHAPER_SYNERGY = flag("shaperSynergyEnabled");
    public static final ModConfigSpec.BooleanValue SILENCE_SYNERGY = flag("silenceSynergyEnabled");
    public static final ModConfigSpec.BooleanValue RAISER_SYNERGY = flag("raiserSynergyEnabled");
    public static final ModConfigSpec.BooleanValue HOST_SYNERGY = flag("hostSynergyEnabled");
    public static final ModConfigSpec.BooleanValue FLOW_SYNERGY = flag("flowSynergyEnabled");
    public static final ModConfigSpec.BooleanValue BOLT_SYNERGY = flag("boltSynergyEnabled");
    public static final ModConfigSpec.BooleanValue REDSTONE_MATERIAL_SYNERGY = flag("redstoneMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue IRON_MATERIAL_SYNERGY = flag("ironMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue COPPER_MATERIAL_SYNERGY = flag("copperMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue GOLD_MATERIAL_SYNERGY = flag("goldMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue LAPIS_MATERIAL_SYNERGY = flag("lapisMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue EMERALD_MATERIAL_SYNERGY = flag("emeraldMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue DIAMOND_MATERIAL_SYNERGY = flag("diamondMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue NETHERITE_MATERIAL_SYNERGY = flag("netheriteMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue AMETHYST_MATERIAL_SYNERGY = flag("amethystMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue QUARTZ_MATERIAL_SYNERGY = flag("quartzMaterialSynergyEnabled");
    public static final ModConfigSpec.BooleanValue UNIFIED_ENCHANTMENTS = flag("unifiedEnchantmentsEnabled");
    public static final ModConfigSpec.BooleanValue ALLOW_COMBINED_PROTECTIONS = flag("allowCombinedProtections");
    public static final ModConfigSpec.BooleanValue ALLOW_COMBINED_WEAPON_DAMAGE = flag("allowCombinedWeaponDamageEnchantments");
    public static final ModConfigSpec.BooleanValue ALLOW_INFINITY_WITH_MENDING = flag("allowInfinityWithMending");
    public static final ModConfigSpec.BooleanValue ALLOW_INFINITY_SPECIAL_ARROWS = flag("allowInfinityWithSpecialArrows");
    public static final ModConfigSpec.BooleanValue ALLOW_MULTISHOT_PIERCING = flag("allowMultishotWithPiercing");
    public static final ModConfigSpec.BooleanValue ALLOW_LOYALTY_RIPTIDE = flag("allowLoyaltyWithRiptide");
    public static final ModConfigSpec.BooleanValue ALLOW_CHANNELING_RIPTIDE = flag("allowChannelingWithRiptide");
    public static final ModConfigSpec.BooleanValue ALLOW_DENSITY_BREACH = flag("allowDensityWithBreach");
    public static final ModConfigSpec.BooleanValue ALLOW_FORTUNE_SILK_TOUCH = flag("allowFortuneWithSilkTouch");
    public static final ModConfigSpec.BooleanValue ALLOW_DEPTH_FROST_WALKER = flag("allowDepthStriderWithFrostWalker");
    public static final ModConfigSpec.BooleanValue ALLOW_SWORD_ENCHANTMENTS_AXES = flag("allowSwordEnchantmentsOnAxes");
    public static final ModConfigSpec.BooleanValue ALLOW_LOOTING_AXES = flag("allowLootingOnAxes");
    public static final ModConfigSpec.BooleanValue ALLOW_COMBAT_TRIDENTS = flag("allowCombatEnchantmentsOnTridents");
    public static final ModConfigSpec.BooleanValue ALLOW_COMBAT_MACES = flag("allowCombatEnchantmentsOnMaces");
    public static final ModConfigSpec.BooleanValue ALLOW_THORNS_SHIELD = flag("allowThornsOnShield");
    public static final ModConfigSpec.BooleanValue ALLOW_PROTECTION_ELYTRA = flag("allowProtectionOnElytra");
    public static final ModConfigSpec.BooleanValue ALLOW_FEATHER_FALLING_ELYTRA = flag("allowFeatherFallingOnElytra");
    public static final ModConfigSpec.BooleanValue ALLOW_INFINITY_CROSSBOW = flag("allowInfinityOnCrossbow");
    public static final ModConfigSpec.BooleanValue ALLOW_POWER_CROSSBOW = flag("allowPowerOnCrossbow");
    public static final ModConfigSpec.BooleanValue ALLOW_FLAME_CROSSBOW = flag("allowFlameOnCrossbow");
    public static final ModConfigSpec.BooleanValue REMOVE_ANVIL_TOO_EXPENSIVE = flag("removeAnvilTooExpensiveLimit");
    public static final ModConfigSpec.IntValue MAXIMUM_ANVIL_COST = B.defineInRange("maximumAnvilCost", 100, 40, 10000);
    public static final ModConfigSpec.EnumValue<ToolMode> DEFAULT_SILK_FORTUNE_MODE = B.defineEnum(
            "defaultSilkFortuneMode", ToolMode.SILK_TOUCH);
    public static final ModConfigSpec.BooleanValue AUTO_TOOL_SWAP = flag("autoToolSwapEnabled");
    public static final ModConfigSpec.BooleanValue AUTO_TOOL_INVENTORY_MODE = flag("autoToolSwapInventoryModeEnabled");
    public static final ModConfigSpec.IntValue AUTO_TOOL_MINIMUM_DURABILITY = B.defineInRange("autoToolMinimumDurabilityPercent", 5, 0, 99);
    public static final ModConfigSpec.BooleanValue AUTO_WEAPON_SWAP = B.define("autoWeaponSwapEnabled", false);
    public static final ModConfigSpec.BooleanValue ALLOW_DOWNWARD_BEACON_REDIRECT = B.define("allowDownwardBeaconRedirect", true);
    public static final ModConfigSpec.DoubleValue OBSIDIAN_HASTE_MULTIPLIER = number("obsidianHasteMultiplier", 1.25, 1, 10);
    public static final ModConfigSpec.DoubleValue HEAVY_STRENGTH_MULTIPLIER = number("heavyStrengthMultiplier", 2, 1, 10);
    public static final ModConfigSpec.DoubleValue ELYTRA_DAMAGE_MULTIPLIER = number("elytraSlowFallingDamageMultiplier", .5, 0, 1);
    public static final ModConfigSpec.DoubleValue JUMP_BOOST_VERTICAL_BONUS = number("jumpBoostPowderSnowVerticalBonus", .045, 0, .5);
    public static final ModConfigSpec.DoubleValue DURABILITY_WARNING_THRESHOLD = number("durabilityWarningThreshold", .10, .01, .50);
    public static final ModConfigSpec.DoubleValue STRENGTH_AXE_ATTACK_SPEED_BONUS = number("strengthAxeAttackSpeedBonus", .10, 0, 1);
    public static final ModConfigSpec.IntValue STRENGTH_SHIELD_DISABLE_TICKS = B.defineInRange("strengthShieldDisableTicks", 80, 1, 100);
    public static final ModConfigSpec.IntValue MAXIMUM_BEACON_BEAM_DISTANCE = B.defineInRange("maximumBeaconBeamDistance", 256, 16, 2048);
    public static final ModConfigSpec.IntValue MAXIMUM_BEACON_REDIRECTS = B.defineInRange("maximumBeaconRedirects", 8, 0, 64);

    // --- Mount Improvements -----------------------------------------------------------------
    public static final ModConfigSpec.BooleanValue MOUNT_IMPROVEMENTS = flag("mountImprovementsEnabled");
    public static final ModConfigSpec.BooleanValue TAMED_ANIMAL_HORN_GLOW = flag("tamedAnimalHornGlowEnabled");
    public static final ModConfigSpec.IntValue TAMED_ANIMAL_HORN_RANGE = intRange("tamedAnimalHornRangeBlocks", 128, 16, 256);
    public static final ModConfigSpec.IntValue TAMED_ANIMAL_HORN_GLOW_TICKS = intRange("tamedAnimalHornGlowTicks", 100, 20, 1200);
    public static final ModConfigSpec.BooleanValue MOUNTED_HORSE_LEAF_PASSING = flag("mountedHorseLeafPassingEnabled");
    public static final ModConfigSpec.BooleanValue HORSE_RIDER_FROST_WALKER = flag("horseRiderFrostWalkerEnabled");
    public static final ModConfigSpec.BooleanValue HORSE_ENDER_PEARL_TELEPORT = flag("horseEnderPearlTeleportEnabled");
    public static final ModConfigSpec.BooleanValue HORSE_DOUBLE_RIDING = flag("horseDoubleRidingEnabled");
    public static final ModConfigSpec.BooleanValue HORSE_ARMOR_ENCHANTMENTS = flag("horseArmorEnchantmentsEnabled");

    // --- Grindstone Disenchanting --------------------------------------------------------------
    public static final ModConfigSpec.BooleanValue GRINDSTONE_DISENCHANTING = flag("grindstoneDisenchantingEnabled");

    // --- Spawner Tweaks -----------------------------------------------------------------------
    // Every value a Spawner Tweak modifier can ever apply is defined here. Nothing in the
    // spawner package hardcodes no balance step, floor or ceiling; it all reads from this section.
    public static final ModConfigSpec.BooleanValue SPAWNER_TWEAKS = flag("spawnerTweaksEnabled");
    /** Hard floor, in ticks, that MinSpawnDelay/MaxSpawnDelay can never go below. */
    public static final ModConfigSpec.IntValue SPAWNER_DELAY_FLOOR_TICKS = intRange("spawnerTweaksDelayFloorTicks", 20, 5, 100);
    /** Minimum gap, in ticks, MaxSpawnDelay must keep above MinSpawnDelay. */
    public static final ModConfigSpec.IntValue SPAWNER_DELAY_GAP_TICKS = intRange("spawnerTweaksDelayGapTicks", 10, 1, 100);
    /** Sugar: ticks shaved off MinSpawnDelay per application. Applications stop at the global delay floor. */
    public static final ModConfigSpec.IntValue SPAWNER_SUGAR_STEP_TICKS = intRange("spawnerTweaksSugarStepTicks", 20, 1, 100);
    /** Clock: ticks shaved off MaxSpawnDelay per application. */
    public static final ModConfigSpec.IntValue SPAWNER_CLOCK_STEP_TICKS = intRange("spawnerTweaksClockStepTicks", 60, 1, 200);
    /** Fermented Spider Eye: extra mobs spawned per cycle, and the absolute ceiling. */
    public static final ModConfigSpec.IntValue SPAWNER_SPAWN_COUNT_STEP = intRange("spawnerTweaksSpawnCountStep", 1, 1, 4);
    public static final ModConfigSpec.IntValue SPAWNER_SPAWN_COUNT_MAX = intRange("spawnerTweaksSpawnCountMax", 8, 4, 16);
    /** Ghast Tear: extra nearby-entity headroom per application, and the absolute ceiling. */
    public static final ModConfigSpec.IntValue SPAWNER_NEARBY_LIMIT_STEP = intRange("spawnerTweaksNearbyLimitStep", 2, 1, 8);
    public static final ModConfigSpec.IntValue SPAWNER_NEARBY_LIMIT_MAX = intRange("spawnerTweaksNearbyLimitMax", 20, 6, 64);
    /** Prismarine Crystals: extra player-activation range (blocks) per application, and the absolute ceiling. */
    public static final ModConfigSpec.IntValue SPAWNER_ACTIVATION_RANGE_STEP = intRange("spawnerTweaksActivationRangeStep", 8, 1, 32);
    public static final ModConfigSpec.IntValue SPAWNER_ACTIVATION_RANGE_MAX = intRange("spawnerTweaksActivationRangeMax", 64, 16, 256);
    /** Blaze Powder: extra spawn-area radius (blocks) per application, and the absolute ceiling. */
    public static final ModConfigSpec.IntValue SPAWNER_SPAWN_RANGE_STEP = intRange("spawnerTweaksSpawnRangeStep", 1, 1, 4);
    public static final ModConfigSpec.IntValue SPAWNER_SPAWN_RANGE_MAX = intRange("spawnerTweaksSpawnRangeMax", 8, 4, 16);
    /** Soul Lantern: extra tolerated block-light level per application, and the absolute ceiling (0-15). */
    public static final ModConfigSpec.IntValue SPAWNER_LIGHT_TOLERANCE_STEP = intRange("spawnerTweaksLightToleranceStep", 4, 1, 15);
    public static final ModConfigSpec.IntValue SPAWNER_LIGHT_TOLERANCE_MAX = intRange("spawnerTweaksLightToleranceMax", 15, 0, 15);
    /** Nether Star: base weight of each vanilla variant unlocked beside the original mob. */
    public static final ModConfigSpec.DoubleValue SPAWNER_VARIANT_BASE_WEIGHT_PERCENT = number("spawnerTweaksVariantBaseWeightPercent", .10, .01, .25);
    /** Wool (any color): chance to mute the Spawner's own spawn-cycle sound cue, and the absolute ceiling. Never reaches 100%. */
    public static final ModConfigSpec.DoubleValue SPAWNER_WOOL_SOUND_STEP_PERCENT = number("spawnerTweaksWoolSoundStepPercent", .10, .01, .30);
    public static final ModConfigSpec.DoubleValue SPAWNER_WOOL_SOUND_MAX_PERCENT = number("spawnerTweaksWoolSoundMaxPercent", .80, .10, .80);
    /** Emerald Block: extra chance per drop to duplicate one unit, and the absolute ceiling (kept low to not compete with Looting). */
    public static final ModConfigSpec.DoubleValue SPAWNER_EMERALD_DROP_STEP_PERCENT = number("spawnerTweaksEmeraldDropStepPercent", .02, .01, .05);
    public static final ModConfigSpec.DoubleValue SPAWNER_EMERALD_DROP_MAX_PERCENT = number("spawnerTweaksEmeraldDropMaxPercent", .10, .05, .10);
    /** Lapis Lazuli Block: extra experience percentage on death, and the absolute ceiling. */
    public static final ModConfigSpec.DoubleValue SPAWNER_LAPIS_XP_STEP_PERCENT = number("spawnerTweaksLapisXpStepPercent", .02, .01, .05);
    public static final ModConfigSpec.DoubleValue SPAWNER_LAPIS_XP_MAX_PERCENT = number("spawnerTweaksLapisXpMaxPercent", .10, .05, .10);
    /** Amethyst Shard: extra chance to enchant a piece of equipment the mob already spawned with, and the absolute ceiling. Deliberately slight. */
    public static final ModConfigSpec.DoubleValue SPAWNER_AMETHYST_EQUIPMENT_STEP_PERCENT = number("spawnerTweaksAmethystEquipmentStepPercent", .02, .01, .05);
    public static final ModConfigSpec.DoubleValue SPAWNER_AMETHYST_EQUIPMENT_MAX_PERCENT = number("spawnerTweaksAmethystEquipmentMaxPercent", .10, .05, .20);
    /** Pointed Dripstone: percentage shaved off a spawned mob's starting max health per application, and the absolute ceiling. The mob always spawns at full (reduced) health, never damaged. */
    public static final ModConfigSpec.DoubleValue SPAWNER_DRIPSTONE_HEALTH_STEP_PERCENT = number("spawnerTweaksDripstoneHealthStepPercent", .05, .01, .10);
    public static final ModConfigSpec.DoubleValue SPAWNER_DRIPSTONE_HEALTH_MAX_PERCENT = number("spawnerTweaksDripstoneHealthMaxPercent", .30, .10, .30);
    /** Dragon's Breath: extra relative weight given to any non-primary SpawnPotentials entry (a "variant" spawn option), and the absolute ceiling. The primary (first) entry always stays the most common. */
    public static final ModConfigSpec.DoubleValue SPAWNER_DRAGON_BREATH_VARIANT_STEP_PERCENT = number("spawnerTweaksDragonBreathVariantStepPercent", .05, .01, .15);
    public static final ModConfigSpec.DoubleValue SPAWNER_DRAGON_BREATH_VARIANT_MAX_PERCENT = number("spawnerTweaksDragonBreathVariantMaxPercent", .40, .10, .45);

    // --- World Evolution ---------------------------------------------------------------------
    // Percentages below are stored as fractions: 0.10 means ten percentage points.
    public static final ModConfigSpec.BooleanValue WORLD_EVOLUTION = B.comment(
            "Gradually strengthens hostile mobs as the shared world progresses.")
            .define("worldEvolutionEnabled", true);
    public static final ModConfigSpec.IntValue EVOLUTION_MAX_TIME_DAYS = B.comment(
            "World days needed to reach the full time contribution. Uses dayTime, not player play time.")
            .defineInRange("worldEvolutionMaximumTimeDays", 250, 1, 100000);
    public static final ModConfigSpec.DoubleValue EVOLUTION_TIME_MAX = B.comment(
            "Maximum progression contributed by world time.")
            .defineInRange("worldEvolutionTimeMaximum", .50, 0.0, 1.0);
    public static final ModConfigSpec.DoubleValue EVOLUTION_NETHER = evolutionPercent("worldEvolutionNetherBonus", .05, "First global visit to the Nether.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_END = evolutionPercent("worldEvolutionEndBonus", .10, "First global visit to the End.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_WITHER = evolutionPercent("worldEvolutionWitherBonus", .10, "First Wither defeat.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_DRAGON = evolutionPercent("worldEvolutionDragonBonus", .15, "First Ender Dragon defeat.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_ANCIENT_CITY = evolutionPercent("worldEvolutionAncientCityBonus", .03, "First Ancient City entered.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_MAX_RAID = evolutionPercent("worldEvolutionMaximumRaidBonus", .02, "First level-five raid victory.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_MONUMENT = evolutionPercent("worldEvolutionOceanMonumentBonus", .02, "First monument cleared of its three Elder Guardians.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_MANSION = evolutionPercent("worldEvolutionWoodlandMansionBonus", .01, "First Woodland Mansion entered.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_TRIAL_CHAMBER = evolutionPercent("worldEvolutionTrialChamberBonus", .02, "First Trial Chamber vault opened.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_MAX_HEALTH = evolutionAttribute("worldEvolutionMaximumHealthBonus", 1.00, "Maximum-health bonus at full progression.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_ATTACK_DAMAGE = evolutionAttribute("worldEvolutionAttackDamageBonus", .50, "Attack-damage bonus at full progression.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_MOVEMENT_SPEED = evolutionAttribute("worldEvolutionMovementSpeedBonus", .30, "Movement-speed bonus at full progression.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_KNOCKBACK_RESISTANCE = evolutionAttribute("worldEvolutionKnockbackResistanceBonus", .15, "Knockback-resistance bonus at full progression.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_FOLLOW_RANGE = evolutionAttribute("worldEvolutionFollowRangeBonus", .20, "Follow-range bonus at full progression.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_ARMOR = evolutionAttribute("worldEvolutionArmorBonus", .10, "Armor bonus at full progression.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_ATTACK_KNOCKBACK = evolutionAttribute("worldEvolutionAttackKnockbackBonus", .10, "Attack-knockback bonus at full progression.");
    public static final ModConfigSpec.DoubleValue EVOLUTION_LOCAL_DIFFICULTY = B.comment(
            "Maximum extra multiplier contributed by vanilla local difficulty. 0.10 means at most 10% more of this mod's bonus.")
            .defineInRange("worldEvolutionLocalDifficultyInfluence", .10, 0.0, .10);
    public static final ModConfigSpec.BooleanValue EVOLUTION_RARE_EVENTS = B.comment(
            "Allows small additive increases to compatible vanilla rare outcomes.")
            .define("worldEvolutionRareEventsEnabled", true);
    public static final ModConfigSpec.DoubleValue EVOLUTION_SPIDER_JOCKEY = rarePercent("worldEvolutionSpiderJockeyMaximumBonus", .03);
    public static final ModConfigSpec.DoubleValue EVOLUTION_CHICKEN_JOCKEY = rarePercent("worldEvolutionChickenJockeyMaximumBonus", .03);
    public static final ModConfigSpec.DoubleValue EVOLUTION_SKELETON_TRAP = rarePercent("worldEvolutionSkeletonHorseTrapMaximumBonus", .02);
    public static final ModConfigSpec.DoubleValue EVOLUTION_SPIDER_EFFECT = rarePercent("worldEvolutionSpiderEffectMaximumBonus", .05);
    public static final ModConfigSpec.DoubleValue EVOLUTION_SPIDER_INVISIBLE = rarePercent("worldEvolutionSpiderInvisibleMaximumBonus", .03);
    public static final ModConfigSpec.DoubleValue EVOLUTION_ARMOR_CHANCE = rarePercent("worldEvolutionMobArmorMaximumBonus", .08);
    public static final ModConfigSpec.DoubleValue EVOLUTION_ENCHANTED_EQUIPMENT = rarePercent("worldEvolutionEnchantedEquipmentMaximumBonus", .06);
    public static final ModConfigSpec.DoubleValue EVOLUTION_BETTER_MATERIAL = rarePercent("worldEvolutionBetterEquipmentMaterialMaximumBonus", .05);
    public static final ModConfigSpec.DoubleValue EVOLUTION_WITHER_SKELETON_SHARPNESS = rarePercent(
            "worldEvolutionWitherSkeletonSharpnessMaximumChance", .10);
    public static final ModConfigSpec.DoubleValue EVOLUTION_WITHER_SKELETON_IRON_SWORD = rarePercent(
            "worldEvolutionWitherSkeletonIronSwordMaximumChance", .05);
    public static final ModConfigSpec.DoubleValue EVOLUTION_WITHER_SKELETON_FIRE_ASPECT = B.comment(
            "Conditional chance that an evolution-granted Wither Skeleton Iron Sword also receives Fire Aspect I.")
            .defineInRange("worldEvolutionWitherSkeletonIronSwordFireAspectChance", .012, 0.0, .10);
    public static final ModConfigSpec.DoubleValue EVOLUTION_ZOMBIE_LEADER = rarePercent(
            "worldEvolutionZombieLeaderMaximumAdditionalChance", .05);
    public static final ModConfigSpec.BooleanValue EVOLUTION_APPLY_BOSSES = B.comment(
            "Applies attribute scaling to Withers and Ender Dragons. Disabled to preserve vanilla boss balance.")
            .define("worldEvolutionApplyToBosses", false);
    public static final ModConfigSpec.BooleanValue EVOLUTION_AGGRESSIVE_NEUTRALS = B.comment(
            "Also scales otherwise-neutral mobs while they have an attack target.")
            .define("worldEvolutionApplyToAggressiveNeutralMobs", false);
    public static final ModConfigSpec.BooleanValue EVOLUTION_MILESTONE_MESSAGE = B.comment(
            "Sends one discreet translated message when a global milestone is first completed.")
            .define("worldEvolutionMilestoneMessages", false);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EVOLUTION_EXCLUDED_ENTITIES = B.comment(
            "Entity IDs never scaled, for example minecraft:creeper.")
            .defineListAllowEmpty("worldEvolutionExcludedEntities", List.of(), ServerConfig::validEntityId);
    public static final ModConfigSpec.ConfigValue<List<? extends String>> EVOLUTION_INCLUDED_ENTITIES = B.comment(
            "Additional mob entity IDs to scale even when they are not in the monster category.")
            .defineListAllowEmpty("worldEvolutionIncludedEntities", List.of(), ServerConfig::validEntityId);

    public static final ModConfigSpec SPEC = B.build();
    private static ModConfigSpec.BooleanValue flag(String n) { return B.define(n, true); }
    private static ModConfigSpec.DoubleValue number(String n,double v,double min,double max) { return B.defineInRange(n,v,min,max); }
    private static ModConfigSpec.IntValue intRange(String n,int v,int min,int max) { return B.defineInRange(n,v,min,max); }
    private static ModConfigSpec.DoubleValue evolutionPercent(String n, double v, String comment) {
        return B.comment(comment).defineInRange(n, v, 0.0, 1.0);
    }
    private static ModConfigSpec.DoubleValue evolutionAttribute(String n, double v, String comment) {
        return B.comment(comment).defineInRange(n, v, 0.0, 4.0);
    }
    private static ModConfigSpec.DoubleValue rarePercent(String n, double v) {
        return B.comment("Maximum additive chance at full world progression.").defineInRange(n, v, 0.0, .10);
    }
    private static boolean validEntityId(Object value) {
        return value instanceof String id && id.matches("[a-z0-9_.-]+:[a-z0-9_./-]+");
    }
    private ServerConfig() {}
}
