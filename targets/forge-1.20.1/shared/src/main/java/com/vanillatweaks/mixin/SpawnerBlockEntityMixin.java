package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.spawner.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(SpawnerBlockEntity.class)
public abstract class SpawnerBlockEntityMixin implements SpawnerTweakAttachments.Storage {
    @Unique private SpawnerTweakData vt$data=SpawnerTweakData.EMPTY;
    public SpawnerTweakData vanillaTweaks$get(){return vt$data;}
    public void vanillaTweaks$set(SpawnerTweakData data){vt$data=data;}
    @Inject(method="saveAdditional",at=@At("TAIL"))
    private void vt$save(CompoundTag tag,CallbackInfo ci){SpawnerTweakData.CODEC.encodeStart(NbtOps.INSTANCE,vt$data).result().ifPresent(x->tag.put("VanillaTweaksSpawner",x));}
    @Inject(method="load",at=@At("TAIL"))
    private void vt$load(CompoundTag tag,CallbackInfo ci){vt$data=SpawnerTweakData.CODEC.parse(NbtOps.INSTANCE,tag.getCompound("VanillaTweaksSpawner")).result().orElse(SpawnerTweakData.EMPTY);}
    @Inject(method="onlyOpCanSetNbt",at=@At("HEAD"),cancellable=true)
    private void vt$allow(CallbackInfoReturnable<Boolean> cir){if(ServerConfig.SILK_TOUCH_SPAWNERS.get())cir.setReturnValue(false);}
}
