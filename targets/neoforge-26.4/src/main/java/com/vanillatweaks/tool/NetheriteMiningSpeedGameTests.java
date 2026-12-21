package com.vanillatweaks.tool;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(VanillaTweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NetheriteMiningSpeedGameTests {
    @GameTest(template = "spawner_tweaks")
    public static void netheriteToolsMineAtGoldSpeed(GameTestHelper helper) {
        float goldSpeed = Tiers.GOLD.getSpeed();

        speed(helper, Items.NETHERITE_PICKAXE.getDefaultInstance(), Blocks.STONE.defaultBlockState(), goldSpeed, "Netherite Pickaxe on Stone");
        speed(helper, Items.NETHERITE_AXE.getDefaultInstance(), Blocks.OAK_LOG.defaultBlockState(), goldSpeed, "Netherite Axe on Oak Log");
        speed(helper, Items.NETHERITE_SHOVEL.getDefaultInstance(), Blocks.DIRT.defaultBlockState(), goldSpeed, "Netherite Shovel on Dirt");
        speed(helper, Items.NETHERITE_HOE.getDefaultInstance(), Blocks.HAY_BLOCK.defaultBlockState(), goldSpeed, "Netherite Hoe on Hay Block");

        speed(helper, Items.GOLDEN_PICKAXE.getDefaultInstance(), Blocks.STONE.defaultBlockState(), goldSpeed, "Gold Pickaxe on Stone (unchanged)");
        // Swords carry their own vanilla Tool component solely for cutting cobwebs (speed 15.0,
        // unrelated to Tiers.NETHERITE); we never touch Items.NETHERITE_SWORD, so it must be
        // exactly the vanilla value here, not Gold's.
        speed(helper, Items.NETHERITE_SWORD.getDefaultInstance(), Blocks.COBWEB.defaultBlockState(), 15.0F, "Netherite Sword on Cobweb (unaffected)");
        speed(helper, Items.NETHERITE_SWORD.getDefaultInstance(), Blocks.STONE.defaultBlockState(), 1.0F, "Netherite Sword on Stone (unaffected)");

        ItemStack pickaxe = Items.NETHERITE_PICKAXE.getDefaultInstance();

        // Mining level intact: Netherite must still be marked correct-for-drops on a
        // netherite-only block (Ancient Debris requires the Netherite tier's own tag).
        Tool pickaxeTool = pickaxe.get(DataComponents.TOOL);
        helper.assertTrue(pickaxeTool != null, "Netherite Pickaxe lost its Tool component");
        helper.assertTrue(pickaxeTool.isCorrectForDrops(Blocks.ANCIENT_DEBRIS.defaultBlockState()),
            "Netherite Pickaxe can no longer correctly mine Ancient Debris (mining level regressed)");
        helper.assertTrue(!Items.GOLDEN_PICKAXE.getDefaultInstance().get(DataComponents.TOOL).isCorrectForDrops(Blocks.ANCIENT_DEBRIS.defaultBlockState()),
            "Gold Pickaxe should still be unable to correctly mine Ancient Debris");

        // Durability, attack damage and enchantment value come straight from Tiers.NETHERITE and
        // are untouched by the Tool-component swap.
        helper.assertTrue(pickaxe.getMaxDamage() == Tiers.NETHERITE.getUses(), "Netherite Pickaxe durability changed");
        helper.assertTrue(Tiers.NETHERITE.getEnchantmentValue() == 15, "Netherite enchantment value changed");

        helper.succeed();
    }

    private static void speed(GameTestHelper helper, ItemStack stack, net.minecraft.world.level.block.state.BlockState state, float expected, String label) {
        Tool tool = stack.get(DataComponents.TOOL);
        float actual = tool != null ? tool.getMiningSpeed(state) : 1.0F;
        helper.assertTrue(Math.abs(actual - expected) < 0.001F, label + ": expected " + expected + " but was " + actual);
    }
}
