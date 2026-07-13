package com.vanillatweaks.spawner;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;

import java.util.function.BiConsumer;

/**
 * Definition of a single Spawner Tweak modifier: which vanilla item triggers it and the effect it
 * writes into a {@link SpawnerStatDraft}. This is the single source of truth the interaction
 * handler and the summary builder both read from, so adding a new modifier never requires
 * touching an if/else chain.
 *
 * @param id              stable identifier, also used as the translation-key suffix
 * @param item             the vanilla item that applies this modifier
 * @param sound            vanilla sound played on a successful application
 * @param particle         vanilla particle played on a successful application
 * @param effect           mutates the working draft; receives the total application count after this one
 */
public record SpawnerTweakModifier(
        ResourceLocation id,
        Item item,
        SoundEvent sound,
        SimpleParticleType particle,
        BiConsumer<SpawnerStatDraft, Integer> effect
) {
    public String translationKey() {
        return "spawner_tweaks.attribute." + id.getPath();
    }
}
