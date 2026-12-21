package com.vanillatweaks.spawner;

import com.mojang.datafixers.util.Either;
import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;


import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;

/**
 * Applies the per-mob Spawner Tweak effects (Pointed Dripstone, Emerald Block, Lapis Lazuli
 * Block, Amethyst Shard) using Forge mob-spawning and living-entity events. Capture the origin in FinalizeSpawn,
 * then apply bonuses after vanilla initializes health and equipment.
 */
public final class SpawnerMobInfluenceHandler {
    private static final Map<LivingEntity, SpawnerTweakData> PENDING =
            Collections.synchronizedMap(new WeakHashMap<>());

    public static void onFinalizeSpawn(MobSpawnEvent.FinalizeSpawn event) {
        if (!ServerConfig.SPAWNER_TWEAKS.get()) return;
        net.minecraft.world.level.BaseSpawner spawner = event.getSpawner();
        if (spawner == null) return;
        BlockEntity blockEntity = spawner.getSpawnerBlockEntity();
        if (!(blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity)) return;

        SpawnerTweakData data = SpawnerTweakAttachments.get(spawnerBlockEntity);
        if (data.isEmpty()) return;

        PENDING.put(event.getEntity(), data);
    }

    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) return;
        if (!(event.getEntity() instanceof LivingEntity entity)) return;
        SpawnerTweakData data = PENDING.remove(entity);
        if (data == null || !ServerConfig.SPAWNER_TWEAKS.get()) return;

        double healthReduction = SpawnerTweakEngine.dripstoneHealthReductionPercent(data);
        if (healthReduction > 0) {
            var maxHealth = entity.getAttribute(Attributes.MAX_HEALTH);
            if (maxHealth != null) {
                double reduced = maxHealth.getBaseValue() * (1.0 - healthReduction);
                maxHealth.setBaseValue(reduced);
                entity.setHealth((float) reduced);
            }
        }

        SpawnerMobInfluence influence = SpawnerTweakEngine.computeMobInfluence(data);
        if (!influence.isNone()) {
            SpawnerTweakAttachments.set(entity, influence);
            enchantExistingSpawnEquipment(entity, influence);
        }
    }

    private static void enchantExistingSpawnEquipment(LivingEntity entity, SpawnerMobInfluence influence) {
        if (influence.equipmentEnchantBonusPercent() <= 0) return;
        RandomSource random = entity.getRandom();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack equipped = entity.getItemBySlot(slot);
            if (equipped.isEmpty() || !equipped.isEnchantable()) continue;
            ItemEnchantments existing = equipped.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
            if (!existing.isEmpty() || random.nextDouble() >= influence.equipmentEnchantBonusPercent()) continue;
            EnchantmentHelper.enchantItem(random, equipped, 15, entity.level().registryAccess(), java.util.Optional.empty());
        }
    }

    public static void onLivingDrops(LivingDropsEvent event) {
        if (!ServerConfig.SPAWNER_TWEAKS.get()) return;
        SpawnerMobInfluence influence = SpawnerTweakAttachments.get(event.getEntity());
        if (influence.dropBonusPercent() <= 0) return;

        RandomSource random = event.getEntity().getRandom();
        for (ItemEntity itemEntity : event.getDrops()) {
            ItemStack stack = itemEntity.getItem();
            if (!stack.isEmpty() && stack.getCount() < stack.getMaxStackSize() && random.nextDouble() < influence.dropBonusPercent()) {
                stack.grow(1);
            }
        }
    }

    public static void onExperienceDrop(LivingExperienceDropEvent event) {
        if (!ServerConfig.SPAWNER_TWEAKS.get()) return;
        SpawnerMobInfluence influence = SpawnerTweakAttachments.get(event.getEntity());
        if (influence.xpBonusPercent() <= 0) return;

        int base = event.getDroppedExperience();
        double exactBonus = base * influence.xpBonusPercent();
        int bonus = Mth.floor(exactBonus);
        if (event.getEntity().getRandom().nextDouble() < exactBonus - bonus) bonus++;
        event.setDroppedExperience(base + bonus);
    }

    private SpawnerMobInfluenceHandler() {}
}
