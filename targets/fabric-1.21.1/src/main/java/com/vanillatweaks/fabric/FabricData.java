package com.vanillatweaks.fabric;
import net.fabricmc.fabric.api.attachment.v1.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;
public final class FabricData {
    private static final AttachmentType<CompoundTag> DATA=AttachmentRegistry.create(ResourceLocation.fromNamespaceAndPath("vanillatweaks","persistent_data"), b->b.initializer(CompoundTag::new).persistent(CompoundTag.CODEC).copyOnDeath());
    public static CompoundTag persistent(Entity entity){return entity.getAttachedOrCreate(DATA);}
}