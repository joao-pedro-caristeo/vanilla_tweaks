package com.vanillatweaks.tool;

import com.vanillatweaks.config.StartupConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

import java.util.Optional;

/**
 * Gives Netherite's four mining tools Gold's base destroy-speed (12.0F, vs Netherite's own 9.0F
 * in {@link Tiers#NETHERITE}) while leaving every other Netherite property untouched.
 *
 * <p>Mining speed in 1.21.1 is not read off {@link net.minecraft.world.item.Tier} at use time; it
 * is baked once into each item's default {@code minecraft:tool} component
 * ({@link Tool#getMiningSpeed}), and everything else the vanilla formula layers on top of that
 * base value (Efficiency, which in 1.21 grants the {@code minecraft:mining_efficiency} attribute;
 * Haste/Mining Fatigue; the block_break_speed/submerged_mining_speed attributes; the airborne
 * penalty) is applied afterwards in {@code Player.getDigSpeed}, so swapping only this base value
 * is sufficient and composes correctly with all of it - see
 * net.minecraft.world.item.Tiers#GOLD/NETHERITE and net.minecraft.world.item.component.Tool.
 *
 * <p>We deliberately reuse Netherite's own {@code INCORRECT_FOR_NETHERITE_TOOL} block tag for the
 * "denies drops" rule, so the tool keeps mining (and correctly harvesting) every block it always
 * could; only the numeric speed for blocks it IS correct for changes.
 *
 * <p>NeoForge only allows this component swap during {@link ModifyDefaultComponentsEvent}, a
 * one-shot mod-bus window that fires before any server/world exists - a regular
 * {@code ServerConfig} value would still be at its file-less default at that point (see
 * {@link StartupConfig}), which is why this reads {@link StartupConfig#NETHERITE_GOLD_MINING_SPEED}
 * instead: STARTUP-type configs are loaded before this event fires.
 */
public final class NetheriteMiningSpeed {
    private NetheriteMiningSpeed() {}

    public static void apply(ModifyDefaultComponentsEvent event) {
        if (!StartupConfig.NETHERITE_GOLD_MINING_SPEED.get()) return;
        float goldSpeed = ToolMaterial.GOLD.speed();
        applyTo(event, Items.NETHERITE_PICKAXE, BlockTags.MINEABLE_WITH_PICKAXE, goldSpeed);
        applyTo(event, Items.NETHERITE_AXE, BlockTags.MINEABLE_WITH_AXE, goldSpeed);
        applyTo(event, Items.NETHERITE_SHOVEL, BlockTags.MINEABLE_WITH_SHOVEL, goldSpeed);
        applyTo(event, Items.NETHERITE_HOE, BlockTags.MINEABLE_WITH_HOE, goldSpeed);
    }

    private static void applyTo(ModifyDefaultComponentsEvent event, Item item, TagKey<Block> mineableTag, float speed) {
        Tool original = item.components().get(DataComponents.TOOL);
        if (original == null) return;
        Tool tool = new Tool(original.rules().stream()
                .map(rule -> rule.speed().isPresent() ? new Tool.Rule(rule.blocks(), Optional.of(speed), rule.correctForDrops()) : rule)
                .toList(), original.defaultMiningSpeed(), original.damagePerBlock(), original.canDestroyBlocksInCreative());
        event.modify(item, builder -> builder.set(DataComponents.TOOL, tool));
    }
}
