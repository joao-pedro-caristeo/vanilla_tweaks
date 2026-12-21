package com.vanillatweaks.legacy;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
public interface LegacyData {
    CompoundTag vanillaTweaks$data();
    static CompoundTag of(Entity entity){return ((LegacyData)entity).vanillaTweaks$data();}
}
