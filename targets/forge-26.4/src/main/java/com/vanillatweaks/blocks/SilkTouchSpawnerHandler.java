package com.vanillatweaks.blocks;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import java.util.List;

public final class SilkTouchSpawnerHandler {
    private static boolean eligible(ServerLevel level, BlockState state, ItemInstance tool) {
        return ServerConfig.SILK_TOUCH_SPAWNERS.get() && state.is(Blocks.SPAWNER) && tool.is(Items.NETHERITE_PICKAXE)
                && EnchantmentHelper.getItemEnchantmentLevel(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                        .getOrThrow(Enchantments.SILK_TOUCH), tool) > 0;
    }

    public static void beforeBreak(BlockEvent.BreakEvent event) {
        if (event.getLevel() instanceof ServerLevel level && eligible(level, event.getState(), event.getPlayer().getMainHandItem()))
            event.setExpToDrop(0);
    }

    public static List<ItemStack> drops(ServerLevel level, BlockState state, BlockEntity blockEntity, ItemInstance tool, List<ItemStack> vanilla) {
        if (blockEntity == null || !eligible(level, state, tool)) return vanilla;
        ItemStack spawner = new ItemStack(Items.SPAWNER);
        var saved = blockEntity.saveWithoutMetadata(level.registryAccess());
        var custom = blockEntity.saveCustomOnly(level.registryAccess());
        spawner.applyComponents(blockEntity.collectComponents());
        spawner.set(DataComponents.BLOCK_ENTITY_DATA, TypedEntityData.of(blockEntity.getType(), custom));
        String entityId = saved.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", "");
        Identifier parsed = Identifier.tryParse(entityId);
        if(parsed != null) level.registryAccess().lookupOrThrow(Registries.ENTITY_TYPE).get(parsed)
                .ifPresent(type -> spawner.set(DataComponents.CUSTOM_NAME,
                    Component.translatable("item.vanillatweaks.spawner_with_mob", type.value().getDescription())));
        return List.of(spawner);
    }
    private SilkTouchSpawnerHandler() {}
}
