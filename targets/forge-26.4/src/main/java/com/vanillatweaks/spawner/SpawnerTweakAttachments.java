package com.vanillatweaks.spawner;

import com.vanillatweaks.toolmode.ModDataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;

/** Stores spawner upgrades in vanilla block-entity components and mob bonuses in Forge persistent NBT. */
public final class SpawnerTweakAttachments {
    private static final String MOB_INFLUENCE = "vanillatweaks:spawner_mob_influence";

    public static SpawnerTweakData get(SpawnerBlockEntity spawner) {
        return spawner.components().getOrDefault(ModDataComponents.SPAWNER_TWEAKS.get(), SpawnerTweakData.EMPTY);
    }

    public static void set(SpawnerBlockEntity spawner, SpawnerTweakData data) {
        spawner.setComponents(DataComponentMap.builder().addAll(spawner.components())
                .set(ModDataComponents.SPAWNER_TWEAKS.get(), data).build());
        spawner.setChanged();
    }

    public static SpawnerMobInfluence get(LivingEntity entity) {
        var tag = entity.getPersistentData().get(MOB_INFLUENCE);
        return tag == null ? SpawnerMobInfluence.NONE
                : SpawnerMobInfluence.CODEC.parse(NbtOps.INSTANCE, tag).result().orElse(SpawnerMobInfluence.NONE);
    }

    public static void set(LivingEntity entity, SpawnerMobInfluence influence) {
        entity.getPersistentData().put(MOB_INFLUENCE, SpawnerMobInfluence.CODEC.encodeStart(NbtOps.INSTANCE, influence).getOrThrow());
    }
    private SpawnerTweakAttachments() {}
}
