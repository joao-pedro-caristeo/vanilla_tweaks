package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.spawner.SpawnerMobInfluenceHandler;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.List;
@Mixin(Entity.class)
public abstract class FabricEntityMixin {
 @Inject(method="spawnAtLocation(Lnet/minecraft/world/item/ItemStack;F)Lnet/minecraft/world/entity/item/ItemEntity;",at=@At("RETURN"))
 private void vt$loot(ItemStack stack,float offset,CallbackInfoReturnable<ItemEntity> cir){
    if((Object)this instanceof LivingEntity living&&living.isDeadOrDying()&&cir.getReturnValue()!=null)
        SpawnerMobInfluenceHandler.onLivingDrops(new Events.LivingDropsEvent(living,List.of(cir.getReturnValue())));
 }
}
