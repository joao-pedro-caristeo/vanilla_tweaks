package com.vanillatweaks.blocks;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

@GameTestHolder(VanillaTweaks.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SpawnerCollectionGameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    @GameTest(template = "spawner_tweaks")
    public static void formerModifiersDoNotAlterSpawner(GameTestHelper helper) {
        helper.setBlock(POS, Blocks.SPAWNER);
        SpawnerBlockEntity spawner = helper.getBlockEntity(POS);
        var player = FakePlayerFactory.getMinecraft(helper.getLevel());
        var position = spawner.getBlockPos();
        CompoundTag before = spawner.getSpawner().save(new CompoundTag());

        List<Item> formerModifiers = List.of(Items.SUGAR, Items.CLOCK, Items.FERMENTED_SPIDER_EYE,
                Items.GHAST_TEAR, Items.PRISMARINE_CRYSTALS, Items.BLAZE_POWDER, Items.NETHER_STAR,
                Items.WHITE_WOOL, Items.EMERALD_BLOCK, Items.LAPIS_BLOCK, Items.AMETHYST_SHARD,
                Items.POINTED_DRIPSTONE, Items.SOUL_LANTERN, Items.DRAGON_BREATH);
        ItemStack previous = player.getMainHandItem();
        try {
            for (Item item : formerModifiers) {
                player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
                var hit = new BlockHitResult(Vec3.atCenterOf(position), Direction.UP, position, false);
                var event = new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, position, hit);
                NeoForge.EVENT_BUS.post(event);
                helper.assertTrue(!event.isCanceled(), "Removed spawner interaction still canceled the event");
                helper.assertTrue(player.getMainHandItem().getCount() == 1, "Former modifier was consumed");
                helper.assertTrue(before.equals(spawner.getSpawner().save(new CompoundTag())),
                        "Former modifier altered native spawner fields");
            }
        } finally {
            player.setItemInHand(InteractionHand.MAIN_HAND, previous);
        }
        helper.succeed();
    }

    @GameTest(template = "spawner_tweaks")
    public static void silkTouchPreservesMobAndDropsOneSpawner(GameTestHelper helper) {
        helper.setBlock(POS, Blocks.SPAWNER);
        SpawnerBlockEntity spawner = helper.getBlockEntity(POS);
        var level = helper.getLevel();
        spawner.getSpawner().setEntityId(EntityType.SKELETON, level, level.getRandom(), spawner.getBlockPos());
        var registry = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack tool = new ItemStack(Items.NETHERITE_PICKAXE);
        tool.enchant(registry.getOrThrow(Enchantments.SILK_TOUCH), 1);

        var drops = new ArrayList<ItemEntity>();
        var event = new BlockDropsEvent(level, spawner.getBlockPos(), spawner.getBlockState(), spawner,
                drops, FakePlayerFactory.getMinecraft(level), tool);
        NeoForge.EVENT_BUS.post(event);
        helper.assertTrue(drops.size() == 1 && drops.getFirst().getItem().is(Items.SPAWNER)
                        && drops.getFirst().getItem().getCount() == 1,
                "Silk Touch did not produce exactly one spawner");
        helper.assertTrue(event.getDroppedExperience() == 0, "Spawner collection awarded experience");

        var saved = drops.getFirst().getItem().get(DataComponents.BLOCK_ENTITY_DATA);
        helper.assertTrue(saved != null, "Collected spawner lost its block-entity data");
        var reloaded = new SpawnerBlockEntity(spawner.getBlockPos(), spawner.getBlockState());
        reloaded.loadWithComponents(saved.copyTag(), level.registryAccess());
        helper.assertTrue(spawner.getSpawner().save(new CompoundTag()).equals(reloaded.getSpawner().save(new CompoundTag())),
                "Collected spawner changed native spawn data after restoration");
        helper.succeed();
    }

    private SpawnerCollectionGameTests() {}
}
