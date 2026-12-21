package com.vanillatweaks.spawner;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.resources.ResourceLocation;
public final class SpawnerTweakAttachments {
    public static final AttachmentType<SpawnerTweakData> SPAWNER_TWEAKS=AttachmentRegistry.create(ResourceLocation.fromNamespaceAndPath("vanillatweaks","spawner_tweaks"), b->b.initializer(()->SpawnerTweakData.EMPTY).persistent(SpawnerTweakData.CODEC));
    public static final AttachmentType<SpawnerMobInfluence> MOB_INFLUENCE=AttachmentRegistry.create(ResourceLocation.fromNamespaceAndPath("vanillatweaks","spawner_mob_influence"), b->b.initializer(()->SpawnerMobInfluence.NONE).persistent(SpawnerMobInfluence.CODEC));
    public static void register(){}
}