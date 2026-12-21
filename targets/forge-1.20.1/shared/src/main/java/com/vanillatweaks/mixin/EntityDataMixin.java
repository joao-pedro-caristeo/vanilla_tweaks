package com.vanillatweaks.mixin;
import com.vanillatweaks.legacy.LegacyData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(Entity.class)
public abstract class EntityDataMixin implements LegacyData {
    @Unique private CompoundTag vanillaTweaks$data=new CompoundTag();
    public CompoundTag vanillaTweaks$data(){return vanillaTweaks$data;}
    @Inject(method="saveWithoutId",at=@At("RETURN"))
    private void vt$save(CompoundTag tag,CallbackInfoReturnable<CompoundTag> cir){if(!vanillaTweaks$data.isEmpty())tag.put("VanillaTweaks",vanillaTweaks$data.copy());}
    @Inject(method="load",at=@At("TAIL"))
    private void vt$load(CompoundTag tag,CallbackInfo ci){vanillaTweaks$data=tag.getCompound("VanillaTweaks");}
}
