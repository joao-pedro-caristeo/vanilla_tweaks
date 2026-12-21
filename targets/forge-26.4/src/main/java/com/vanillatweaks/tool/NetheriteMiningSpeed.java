package com.vanillatweaks.tool;

import com.vanillatweaks.config.StartupConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.block.Block;

import java.util.List;

/** Rebuilds the vanilla Netherite tool component when registries are loaded. */
public final class NetheriteMiningSpeed {
    private NetheriteMiningSpeed() {}
    public static void register() {
        applyTo("netherite_pickaxe", BlockTags.MINEABLE_WITH_PICKAXE);
        applyTo("netherite_axe", BlockTags.MINEABLE_WITH_AXE);
        applyTo("netherite_shovel", BlockTags.MINEABLE_WITH_SHOVEL);
        applyTo("netherite_hoe", BlockTags.MINEABLE_WITH_HOE);
    }
    private static void applyTo(String item, TagKey<Block> mineable) {
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.add(
                ResourceKey.create(Registries.ITEM, Identifier.withDefaultNamespace(item)),
                (builder, context, key) -> {
                    if (!StartupConfig.NETHERITE_GOLD_MINING_SPEED.get()) return;
                    var blocks = context.lookupOrThrow(Registries.BLOCK);
                    Tool tool = new Tool(List.of(
                            Tool.Rule.deniesDrops(blocks.getOrThrow(BlockTags.INCORRECT_FOR_NETHERITE_TOOL)),
                            Tool.Rule.minesAndDrops(blocks.getOrThrow(mineable), ToolMaterial.GOLD.speed())),
                            1.0F, 1, true);
                    builder.set(DataComponents.TOOL, tool);
                });
    }
}
