package com.vanillatweaks.spawner;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Automated coverage for the Spawner Tweaks server-authoritative engine: applying a
 * modifier, independently saturating attributes, stacking a repeatable modifier,
 * clamping to the configured floor/ceiling, keeping the min/max-delay invariant valid,
 * combining the Nether Star with ordinary upgrades, and NBT persistence across a
 * save/load cycle.
 *
 * These tests exercise {@link SpawnerTweakData}, {@link SpawnerTweakEngine} and the real
 * vanilla {@link SpawnerBlockEntity} directly, the same objects and validation order the
 * interaction handler uses. They intentionally do not simulate a physical player
 * right-click through the event bus (constructing a fake networked ServerPlayer inside a
 * GameTest is not practical); the interaction handler itself is a thin, purely
 * sequential wrapper around these same calls.
 */
@GameTestHolder(VanillaTweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SpawnerTweakGameTests {
    private static final BlockPos SPAWNER_POS = new BlockPos(1, 1, 1);

    @GameTest(template = "spawner_tweaks")
    public static void appliesValidModifier(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier sugar = modifier("sugar");

        applyOrFail(helper, spawner, sugar);

        SpawnerTweakData data = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        helper.assertTrue(data.countOf(sugar.id()) == 1, "Sugar application was not recorded");
        helper.assertTrue(spawner.getSpawner().save(new CompoundTag()).getShort("MinSpawnDelay") < 200, "MinSpawnDelay was not reduced");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void saturatedAttributeDoesNotBlockOtherUpgrades(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier sugar = modifier("sugar");
        SpawnerTweakModifier lapis = modifier("lapis_block");

        SpawnerTweakData saturatedSugar = saturate(SpawnerTweakData.EMPTY, sugar);
        spawner.setData(SpawnerTweakAttachments.SPAWNER_TWEAKS, saturatedSugar);
        helper.assertTrue(!SpawnerTweakEngine.canApply(saturatedSugar, sugar), "Sugar should stop at the configured delay floor");
        helper.assertTrue(SpawnerTweakEngine.canApply(saturatedSugar, lapis),
                "Saturating Sugar must not prevent an unrelated Lapis upgrade");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void soulLanternSaturatesOnlyLight(GameTestHelper helper) {
        SpawnerTweakModifier soulLantern = modifier("soul_lantern");
        SpawnerTweakModifier emerald = modifier("emerald_block");

        SpawnerTweakData saturatedLight = saturate(SpawnerTweakData.EMPTY, soulLantern);
        helper.assertTrue(!SpawnerTweakEngine.canApply(saturatedLight, soulLantern),
                "Soul Lantern must stop at the configured light ceiling");
        helper.assertTrue(SpawnerTweakEngine.canApply(saturatedLight, emerald),
                "Saturating light must not block an unrelated Emerald upgrade");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void repeatedApplicationsStackProgressively(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier sugar = modifier("sugar");

        applyOrFail(helper, spawner, sugar);
        short afterFirst = spawner.getSpawner().save(new CompoundTag()).getShort("MinSpawnDelay");
        applyOrFail(helper, spawner, sugar);
        short afterSecond = spawner.getSpawner().save(new CompoundTag()).getShort("MinSpawnDelay");

        helper.assertTrue(afterSecond < afterFirst, "A second Sugar application did not further reduce MinSpawnDelay");
        SpawnerTweakData data = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        helper.assertTrue(data.countOf(sugar.id()) == 2, "Sugar application count was not tracked correctly");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void neverGoesBelowTheConfiguredFloor(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier sugar = modifier("sugar");
        SpawnerTweakData saturated = saturate(SpawnerTweakData.EMPTY, sugar);

        SpawnerTweakEngine.applyToBlockEntity(spawner, helper.getLevel(), saturated);
        short minDelay = spawner.getSpawner().save(new CompoundTag()).getShort("MinSpawnDelay");
        helper.assertTrue(minDelay >= 5, "MinSpawnDelay dropped below the hard-coded safety minimum of the config range");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void delayInvariantAlwaysHolds(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier clock = modifier("clock");

        SpawnerTweakData maxedClock = saturate(SpawnerTweakData.EMPTY, clock);

        SpawnerTweakEngine.applyToBlockEntity(spawner, helper.getLevel(), maxedClock);
        CompoundTag saved = spawner.getSpawner().save(new CompoundTag());
        helper.assertTrue(saved.getShort("MinSpawnDelay") <= saved.getShort("MaxSpawnDelay"),
                "MinSpawnDelay exceeded MaxSpawnDelay after saturating Clock applications");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void netherStarCombinesWithOtherUpgrades(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier sugar = modifier("sugar");
        SpawnerTweakModifier netherStar = modifier("nether_star");

        CompoundTag zombieSpawner = spawner.getSpawner().save(new CompoundTag());
        try {
            zombieSpawner.merge(net.minecraft.nbt.TagParser.parseTag(
                    "{SpawnData:{entity:{id:\"minecraft:zombie\"}},SpawnPotentials:[{data:{entity:{id:\"minecraft:zombie\"}},weight:1}]}"));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
        spawner.getSpawner().load(helper.getLevel(), spawner.getBlockPos(), zombieSpawner);

        applyOrFail(helper, spawner, sugar);
        SpawnerTweakData afterSugar = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        helper.assertTrue(SpawnerTweakEngine.canApply(afterSugar, netherStar),
                "Nether Star should combine with an existing ordinary upgrade");
        applyOrFail(helper, spawner, netherStar);
        SpawnerTweakData combined = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        helper.assertTrue(combined.countOf(sugar.id()) == 1 && combined.countOf(netherStar.id()) == 1,
                "Combined modifier applications were not both retained");

        net.minecraft.nbt.ListTag potentials = spawner.getSpawner().save(new CompoundTag()).getList("SpawnPotentials", 10);
        java.util.Set<String> entityIds = new java.util.HashSet<>();
        CompoundTag drownedEntityTag = null;
        for (int i = 0; i < potentials.size(); i++) {
            CompoundTag entityTag = potentials.getCompound(i).getCompound("data").getCompound("entity");
            String entityId = entityTag.getString("id");
            entityIds.add(entityId);
            if (entityId.equals("minecraft:drowned")) drownedEntityTag = entityTag;
        }
        helper.assertTrue(entityIds.contains("minecraft:zombie") && entityIds.contains("minecraft:husk")
                        && entityIds.contains("minecraft:drowned"),
                "Nether Star did not unlock both vanilla Zombie variants");
        helper.assertTrue(drownedEntityTag != null && drownedEntityTag.size() == 1,
                "Drowned variant must contain only its id so vanilla finalizeSpawn rolls natural Trident equipment");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void tweakDataSurvivesNbtRoundTrip(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier blazePowder = modifier("blaze_powder");
        applyOrFail(helper, spawner, blazePowder);

        CompoundTag savedTag = spawner.saveWithFullMetadata(helper.getLevel().registryAccess());
        SpawnerBlockEntity reloaded = new SpawnerBlockEntity(spawner.getBlockPos(), spawner.getBlockState());
        reloaded.loadWithComponents(savedTag, helper.getLevel().registryAccess());

        SpawnerTweakData original = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        SpawnerTweakData reloadedData = reloaded.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        helper.assertTrue(reloadedData.countOf(blazePowder.id()) == original.countOf(blazePowder.id()),
                "Spawner Tweak data attachment did not survive a save/load round trip");

        CompoundTag originalSpawnerTag = spawner.getSpawner().save(new CompoundTag());
        CompoundTag reloadedSpawnerTag = reloaded.getSpawner().save(new CompoundTag());
        helper.assertTrue(originalSpawnerTag.getShort("SpawnRange") == reloadedSpawnerTag.getShort("SpawnRange"),
                "Vanilla spawner NBT (SpawnRange) did not survive a save/load round trip");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void woolMutesSpawnSoundWithinConfiguredCap(GameTestHelper helper) {
        SpawnerTweakModifier wool = modifier("wool");
        SpawnerTweakData saturated = saturate(SpawnerTweakData.EMPTY, wool);

        double muteChance = SpawnerTweakEngine.woolSoundMuteChance(saturated);
        helper.assertTrue(muteChance > 0, "Wool should produce a positive mute chance");
        helper.assertTrue(muteChance <= 0.80, "Wool's mute chance must never exceed the configured 80% ceiling");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void emeraldAndLapisBonusesStayWithinTenPercent(GameTestHelper helper) {
        SpawnerTweakModifier emerald = modifier("emerald_block");
        SpawnerTweakModifier lapis = modifier("lapis_block");
        SpawnerTweakData saturated = saturate(saturate(SpawnerTweakData.EMPTY, emerald), lapis);

        SpawnerMobInfluence influence = SpawnerTweakEngine.computeMobInfluence(saturated);
        helper.assertTrue(influence.dropBonusPercent() > 0 && influence.dropBonusPercent() <= 0.10,
                "Emerald Block's drop bonus must stay within (0, 10%] so it never competes with Looting");
        helper.assertTrue(influence.xpBonusPercent() > 0 && influence.xpBonusPercent() <= 0.10,
                "Lapis Lazuli Block's experience bonus must stay within (0, 10%]");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void amethystEquipmentChanceStaysSlight(GameTestHelper helper) {
        SpawnerTweakModifier amethyst = modifier("amethyst_shard");
        SpawnerTweakData saturated = saturate(SpawnerTweakData.EMPTY, amethyst);

        SpawnerMobInfluence influence = SpawnerTweakEngine.computeMobInfluence(saturated);
        helper.assertTrue(influence.equipmentEnchantBonusPercent() > 0 && influence.equipmentEnchantBonusPercent() <= 0.20,
                "Amethyst Shard's enchanted-equipment bonus must remain slight and bounded");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void dripstoneNeverExceedsThirtyPercentOrKillsTheMob(GameTestHelper helper) {
        SpawnerTweakModifier dripstone = modifier("pointed_dripstone");
        SpawnerTweakData saturated = saturate(SpawnerTweakData.EMPTY, dripstone);

        double reduction = SpawnerTweakEngine.dripstoneHealthReductionPercent(saturated);
        helper.assertTrue(reduction > 0 && reduction <= 0.30, "Pointed Dripstone's health reduction must stay within (0, 30%]");
        helper.assertTrue(reduction < 1.0, "Pointed Dripstone must never be able to reduce starting health to zero");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void dragonsBreathNeverOvertakesThePrimarySpawnEntry(GameTestHelper helper) {
        SpawnerBlockEntity spawner = placeSpawner(helper);
        SpawnerTweakModifier dragonBreath = modifier("dragon_breath");

        CompoundTag tag = spawner.getSpawner().save(new CompoundTag());
        String potentials = "[{data:{entity:{id:\"minecraft:zombie\"}},weight:90},{data:{entity:{id:\"minecraft:husk\"}},weight:10}]";
        try {
            tag.merge(net.minecraft.nbt.TagParser.parseTag("{SpawnPotentials:" + potentials + "}"));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
        spawner.getSpawner().load(helper.getLevel(), spawner.getBlockPos(), tag);

        SpawnerTweakData saturated = saturate(SpawnerTweakData.EMPTY, dragonBreath);
        SpawnerTweakEngine.applyToBlockEntity(spawner, helper.getLevel(), saturated);

        CompoundTag saved = spawner.getSpawner().save(new CompoundTag());
        net.minecraft.nbt.ListTag rebuilt = saved.getList("SpawnPotentials", 10);
        int primaryWeight = rebuilt.getCompound(0).getInt("weight");
        int secondaryWeight = rebuilt.getCompound(1).getInt("weight");
        helper.assertTrue(secondaryWeight > 10, "Dragon's Breath should have boosted the secondary entry's weight");
        helper.assertTrue(primaryWeight > secondaryWeight, "The original (primary) spawn entry must always remain the most common");

        SpawnerTweakEngine.applyToBlockEntity(spawner, helper.getLevel(), saturated, saturated);
        int reappliedWeight = spawner.getSpawner().save(new CompoundTag())
                .getList("SpawnPotentials", 10).getCompound(1).getInt("weight");
        helper.assertTrue(reappliedWeight == secondaryWeight,
                "Reapplying another Tweak must not compound Dragon's Breath weights");
        helper.succeed();
    }

    private static SpawnerBlockEntity placeSpawner(GameTestHelper helper) {
        helper.setBlock(SPAWNER_POS, Blocks.SPAWNER);
        return helper.getBlockEntity(SPAWNER_POS);
    }

    private static void applyOrFail(GameTestHelper helper, SpawnerBlockEntity spawner, SpawnerTweakModifier modifier) {
        SpawnerTweakData data = spawner.getData(SpawnerTweakAttachments.SPAWNER_TWEAKS);
        helper.assertTrue(SpawnerTweakEngine.canApply(data, modifier), "Test setup attempted a saturated application");
        SpawnerTweakData updated = data.withIncrement(modifier.id());
        spawner.setData(SpawnerTweakAttachments.SPAWNER_TWEAKS, updated);
        SpawnerTweakEngine.applyToBlockEntity(spawner, helper.getLevel(), data, updated);
    }

    private static SpawnerTweakModifier modifier(String path) {
        for (SpawnerTweakModifier modifier : SpawnerTweakModifiers.ALL) {
            if (modifier.id().getPath().equals(path)) return modifier;
        }
        throw new IllegalStateException("Unknown Spawner Tweak modifier: " + path);
    }

    private static SpawnerTweakData saturate(SpawnerTweakData data, SpawnerTweakModifier modifier) {
        int guard = 0;
        while (SpawnerTweakEngine.canApply(data, modifier) && guard++ < 100) {
            data = data.withIncrement(modifier.id());
        }
        if (guard >= 100) throw new IllegalStateException("Modifier did not saturate safely: " + modifier.id());
        return data;
    }

    private SpawnerTweakGameTests() {}
}
