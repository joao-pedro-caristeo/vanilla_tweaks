package com.vanillatweaks.spawner;
import com.vanillatweaks.legacy.LegacyData;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
public final class SpawnerTweakAttachments {
    public interface Storage { SpawnerTweakData vanillaTweaks$get(); void vanillaTweaks$set(SpawnerTweakData data); }
    public static SpawnerTweakData get(SpawnerBlockEntity be){return ((Storage)be).vanillaTweaks$get();}
    public static void set(SpawnerBlockEntity be,SpawnerTweakData data){((Storage)be).vanillaTweaks$set(data);be.setChanged();}
    public static SpawnerMobInfluence get(LivingEntity e){
        try {return SpawnerMobInfluence.CODEC.parse(NbtOps.INSTANCE,LegacyData.of(e).getCompound("SpawnerInfluence")).result().orElse(SpawnerMobInfluence.NONE);}
        catch(RuntimeException ignored){return SpawnerMobInfluence.NONE;}
    }
    public static void set(LivingEntity e,SpawnerMobInfluence data){
        SpawnerMobInfluence.CODEC.encodeStart(NbtOps.INSTANCE,data).result().ifPresent(nbt->LegacyData.of(e).put("SpawnerInfluence",nbt));
    }
}
