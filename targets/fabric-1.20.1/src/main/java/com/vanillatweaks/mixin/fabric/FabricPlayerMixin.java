package com.vanillatweaks.mixin.fabric;
import com.vanillatweaks.legacy.Events;
import com.vanillatweaks.mining.MiningSynergyHandler;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Player.class)
public abstract class FabricPlayerMixin {
 @Inject(method="getDestroySpeed",at=@At("RETURN"),cancellable=true)
 private void vt$speed(BlockState state,CallbackInfoReturnable<Float> cir){
    var e=new Events.PlayerEvent.BreakSpeed((Player)(Object)this,state,null,cir.getReturnValue());MiningSynergyHandler.onBreakSpeed(e);cir.setReturnValue(e.getNewSpeed());
 }
}
