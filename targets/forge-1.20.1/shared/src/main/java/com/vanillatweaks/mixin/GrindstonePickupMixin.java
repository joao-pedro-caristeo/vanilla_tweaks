package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.grindstone.GrindstoneDisenchanting;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Slot.class)
public abstract class GrindstonePickupMixin {
 @Inject(method="mayPickup",at=@At("HEAD"),cancellable=true)
 private void vt$pay(Player player,CallbackInfoReturnable<Boolean> cir){
    if(!ServerConfig.GRINDSTONE_DISENCHANTING.get()||player.getAbilities().instabuild||!(player.containerMenu instanceof GrindstoneMenu menu)||menu.getSlot(2)!=(Object)this)return;
    var input=((GrindstoneMenuAccessor)menu).vanillatweaks$getRepairSlots();
    var pick=GrindstoneDisenchanting.firstEnchantment(input.getItem(0),input.getItem(1));
    if(pick!=null&&player.experienceLevel<GrindstoneDisenchanting.removalCost(input.getItem(0),pick.getKey(),pick.getValue()))cir.setReturnValue(false);
 }
}
