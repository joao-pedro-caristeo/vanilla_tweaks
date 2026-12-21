package com.vanillatweaks.mount;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(VanillaTweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MountImprovementsGameTests {
    @GameTest(template = "spawner_tweaks")
    public static void goatHornHighlightsOwnedAnimal(GameTestHelper helper) {
        var player = helper.makeMockServerPlayerInLevel();
        Horse horse = helper.spawn(EntityType.HORSE, new BlockPos(1, 1, 1));
        player.teleportTo(horse.getX(), horse.getY(), horse.getZ() + 2.0D);
        horse.setTamed(true);
        horse.setOwnerUUID(player.getUUID());

        TamedAnimalHornHandler.onHornStarted(new LivingEntityUseItemEvent.Start(
                player, Items.GOAT_HORN.getDefaultInstance(), InteractionHand.MAIN_HAND, 140));

        helper.assertTrue(horse.hasEffect(MobEffects.GLOWING), "The owner's horse was not outlined by the Goat Horn");
        helper.assertTrue(horse.getEffect(MobEffects.GLOWING).getDuration() == 100,
                "Default Goat Horn outline duration should be exactly five seconds");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void horseAcceptsExactlyTwoSupportedPassengers(GameTestHelper helper) {
        Horse horse = helper.spawn(EntityType.HORSE, new BlockPos(1, 1, 1));
        var first = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 2));
        var second = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 2));
        var third = helper.spawn(EntityType.VILLAGER, new BlockPos(1, 1, 2));

        helper.assertTrue(first.startRiding(horse), "Horse rejected its first passenger");
        helper.assertTrue(second.startRiding(horse), "Horse rejected its second passenger");
        helper.assertTrue(!third.startRiding(horse), "Horse accepted more than two passengers");
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void horseArmorAcceptsRequestedEnchantments(GameTestHelper helper) {
        var enchantments = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var armor = Items.DIAMOND_HORSE_ARMOR.getDefaultInstance();
        helper.assertTrue(armor.isEnchantable(), "Horse armor was not accepted by the Enchanting Table");
        helper.assertTrue(EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(
                armor, enchantments.getOrThrow(Enchantments.PROTECTION)), "Protection was rejected on horse armor");
        helper.assertTrue(EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(
                armor, enchantments.getOrThrow(Enchantments.FEATHER_FALLING)), "Feather Falling was rejected on horse armor");
        helper.assertTrue(EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(
                armor, enchantments.getOrThrow(Enchantments.FROST_WALKER)), "Frost Walker was rejected on horse armor");
        helper.succeed();
    }

    private MountImprovementsGameTests() {}
}
