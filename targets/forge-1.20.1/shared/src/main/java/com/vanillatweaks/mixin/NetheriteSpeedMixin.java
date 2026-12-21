package com.vanillatweaks.mixin;
import com.vanillatweaks.tool.NetheriteMiningSpeed;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(DiggerItem.class)
public abstract class NetheriteSpeedMixin {
    @Inject(method="getDestroySpeed",at=@At("RETURN"),cancellable=true)
    private void vt$speed(ItemStack s,BlockState state,CallbackInfoReturnable<Float> cir){cir.setReturnValue(NetheriteMiningSpeed.speed(s,state,cir.getReturnValue()));}
}
