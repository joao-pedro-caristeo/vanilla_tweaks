package com.vanillatweaks.spawner;

import com.vanillatweaks.VanillaTweaks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Registers the data attachments Spawner Tweaks persists: {@link SpawnerTweakData} on a Mob
 * Spawner's BlockEntity, and {@link SpawnerMobInfluence} on any mob it spawns.
 */
public final class SpawnerTweakAttachments {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, VanillaTweaks.MOD_ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SpawnerTweakData>> SPAWNER_TWEAKS =
            ATTACHMENT_TYPES.register("spawner_tweaks", () -> AttachmentType.builder(() -> SpawnerTweakData.EMPTY)
                    .serialize(SpawnerTweakData.CODEC.fieldOf("data"))
                    .build());

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<SpawnerMobInfluence>> MOB_INFLUENCE =
            ATTACHMENT_TYPES.register("spawner_mob_influence", () -> AttachmentType.builder(() -> SpawnerMobInfluence.NONE)
                    .serialize(SpawnerMobInfluence.CODEC.fieldOf("data"))
                    .build());

    public static void register(IEventBus bus) {
        ATTACHMENT_TYPES.register(bus);
    }

    private SpawnerTweakAttachments() {}
}
