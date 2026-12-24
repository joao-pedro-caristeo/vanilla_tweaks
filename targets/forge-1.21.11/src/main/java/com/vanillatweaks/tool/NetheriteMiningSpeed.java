package com.vanillatweaks.tool;

import com.vanillatweaks.config.StartupConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Tool;
import net.minecraftforge.event.GatherComponentsEvent;

import java.util.Optional;
import java.util.Set;

public final class NetheriteMiningSpeed {
    private static final Set<Identifier> TOOLS = Set.of(
            Identifier.withDefaultNamespace("netherite_pickaxe"),
            Identifier.withDefaultNamespace("netherite_axe"),
            Identifier.withDefaultNamespace("netherite_shovel"),
            Identifier.withDefaultNamespace("netherite_hoe"));

    private NetheriteMiningSpeed() {}

    public static void register() {
        GatherComponentsEvent.Item.BUS.addListener(NetheriteMiningSpeed::apply);
    }

    private static void apply(GatherComponentsEvent.Item event) {
        Identifier id = BuiltInRegistries.ITEM.getKey(event.getOwner());
        if (id == null || !TOOLS.contains(id) || !StartupConfig.NETHERITE_GOLD_MINING_SPEED.get()) return;

        Tool original = event.getOriginalComponentMap().get(DataComponents.TOOL);
        if (original == null) return;

        float speed = ToolMaterial.GOLD.speed();
        var rules = original.rules().stream()
                .map(rule -> rule.speed().isPresent()
                        ? new Tool.Rule(rule.blocks(), Optional.of(speed), rule.correctForDrops())
                        : rule)
                .toList();
        event.register(DataComponents.TOOL,
                new Tool(rules, original.defaultMiningSpeed(), original.damagePerBlock(),
                        original.canDestroyBlocksInCreative()));
    }
}
