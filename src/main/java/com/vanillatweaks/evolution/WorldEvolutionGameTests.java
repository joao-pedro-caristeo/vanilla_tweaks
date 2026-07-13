package com.vanillatweaks.evolution;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(VanillaTweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class WorldEvolutionGameTests {
    @GameTest(template = "spawner_tweaks")
    public static void progressionFactsAreUniqueAndPersistent(GameTestHelper helper) {
        WorldProgressionData data = new WorldProgressionData();
        helper.assertTrue(data.complete(EvolutionMilestone.NETHER), "First Nether visit was not accepted");
        helper.assertTrue(!data.complete(EvolutionMilestone.NETHER), "Nether visit was counted more than once");
        data.complete(EvolutionMilestone.WITHER);
        data.recordMonumentElderGuardian();

        CompoundTag saved = data.save(new CompoundTag(), helper.getLevel().registryAccess());
        WorldProgressionData loaded = WorldProgressionData.load(saved, helper.getLevel().registryAccess());
        helper.assertTrue(loaded.has(EvolutionMilestone.NETHER) && loaded.has(EvolutionMilestone.WITHER),
                "One-time progression facts did not survive NBT");
        helper.assertTrue(loaded.monumentElderGuardians() == 1, "Monument guardian counter did not survive NBT");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void rareChanceNeverExceedsItsIndividualCap(GameTestHelper helper) {
        DifficultyInstance maximumLocal = new DifficultyInstance(Difficulty.HARD, 2_000_000L, 4_000_000L, 1.0F);
        double chance = EvolutionRareEvents.chance(.03, 1.0, maximumLocal);
        helper.assertTrue(chance > 0.0 && chance <= .03, "Rare event bonus exceeded its configured three-point cap");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void stableModifiersDoNotDuplicateAndPreserveHealthRatio(GameTestHelper helper) {
        WorldProgressionData global = WorldProgressionData.get(helper.getLevel().getServer());
        global.setManualOverride(.50);
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        zombie.setHealth(zombie.getMaxHealth() * .50F);

        EvolutionMobScaling.apply(zombie, helper.getLevel());
        float firstMaximum = zombie.getMaxHealth();
        float firstRatio = zombie.getHealth() / zombie.getMaxHealth();
        EvolutionMobScaling.apply(zombie, helper.getLevel());

        long modifierCount = zombie.getAttribute(Attributes.MAX_HEALTH).getModifiers().stream()
                .filter(modifier -> modifier.id().getNamespace().equals(VanillaTweaks.MOD_ID)
                        && modifier.id().getPath().startsWith("world_evolution_"))
                .count();
        helper.assertTrue(modifierCount == 1, "Repeated evolution updates duplicated the health modifier");
        helper.assertTrue(Math.abs(zombie.getMaxHealth() - firstMaximum) < .001F, "Repeated update stacked maximum health");
        helper.assertTrue(Math.abs(firstRatio - .50F) < .01F, "Current health percentage was not preserved");
        global.setManualOverride(0.0);
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void passiveAnimalsAreNotEligible(GameTestHelper helper) {
        var cow = helper.spawn(EntityType.COW, new BlockPos(1, 1, 1));
        helper.assertTrue(!EvolutionMobScaling.eligible(cow, false), "A passive animal was accepted by hostile scaling");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void witherSkeletonSharpnessCeilingAdvancesToThree(GameTestHelper helper) {
        helper.assertTrue(EvolutionRareEvents.sharpnessCeiling(.01) == 1,
                "Early progression should limit Wither Skeleton Sharpness to I");
        helper.assertTrue(EvolutionRareEvents.sharpnessCeiling(.50) == 2,
                "Mid progression should limit Wither Skeleton Sharpness to II");
        helper.assertTrue(EvolutionRareEvents.sharpnessCeiling(1.0) == 3,
                "Full progression should allow Wither Skeleton Sharpness III");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void vanillaZombieLeaderStartsAtCorrectHealth(GameTestHelper helper) {
        Zombie zombie = helper.spawn(EntityType.ZOMBIE, new BlockPos(1, 1, 1));
        ResourceLocation leaderId = ResourceLocation.withDefaultNamespace("leader_zombie_bonus");
        zombie.getAttribute(Attributes.MAX_HEALTH).addOrReplacePermanentModifier(new AttributeModifier(
                leaderId, 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        zombie.setHealth(20.0F);

        EvolutionRareEvents.improveZombieLeader(zombie, 0.0,
                helper.getLevel().getCurrentDifficultyAt(zombie.blockPosition()), RandomSource.create(1L));

        helper.assertTrue(Math.abs(zombie.getHealth() - zombie.getMaxHealth()) < .001F,
                "Zombie Leader retained the pre-leader health instead of matching its new maximum");
        helper.assertTrue(zombie.getAttribute(Attributes.MAX_HEALTH).getModifiers().stream()
                        .filter(modifier -> modifier.id().equals(leaderId)).count() == 1,
                "Zombie Leader health correction duplicated its vanilla modifier");
        helper.succeed();
    }

    private WorldEvolutionGameTests() {}
}
