package com.vanillatweaks.blocks;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class SilkTouchSpawnerHandler {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        if (!ServerConfig.SILK_TOUCH_SPAWNERS.get() || !event.getState().is(Blocks.SPAWNER)
                || event.getBlockEntity() == null || !event.getTool().is(Items.NETHERITE_PICKAXE)) return;
        var registry = event.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        if (EnchantmentHelper.getItemEnchantmentLevel(registry.getOrThrow(Enchantments.SILK_TOUCH), event.getTool()) <= 0) return;

        ItemStack spawner = new ItemStack(Items.SPAWNER);
        // Use the vanilla block-entity -> item conversion. Besides avoiding world
        // coordinates, this preserves SpawnData, SpawnPotentials and all spawner
        // timing/range properties in the exact format BlockItem restores on place.
        var blockEntity = event.getBlockEntity();
        var output = net.minecraft.world.level.storage.TagValueOutput.createWithContext(net.minecraft.util.ProblemReporter.DISCARDING, event.getLevel().registryAccess());
        blockEntity.saveWithoutMetadata(output);
        net.minecraft.world.item.BlockItem.setBlockEntityData(spawner, blockEntity.getType(), output);
        spawner.applyComponents(blockEntity.collectComponents());
        var saved = event.getBlockEntity().saveWithoutMetadata(event.getLevel().registryAccess());
        String entityId = saved.getCompoundOrEmpty("SpawnData").getCompoundOrEmpty("entity").getStringOr("id", "");
        java.util.Optional.ofNullable(net.minecraft.resources.Identifier.tryParse(entityId)).flatMap(id -> net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getOptional(id)).ifPresent(type -> spawner.set(DataComponents.CUSTOM_NAME,
                Component.translatable("item.vanillatweaks.spawner_with_mob", type.getDescription())));
        event.getDrops().clear();
        event.getDrops().add(new ItemEntity(event.getLevel(), event.getPos().getX() + .5,
                event.getPos().getY() + .5, event.getPos().getZ() + .5, spawner));
        event.setDroppedExperience(0);
    }
    private SilkTouchSpawnerHandler() {}
}
