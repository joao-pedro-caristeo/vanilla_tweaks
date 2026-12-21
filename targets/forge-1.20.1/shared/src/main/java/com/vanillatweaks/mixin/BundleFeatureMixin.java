package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.*;
import net.minecraft.world.flag.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Item.class)
public abstract class BundleFeatureMixin {
 @Inject(method="requiredFeatures",at=@At("RETURN"),cancellable=true)
 private void vt$enableBundle(CallbackInfoReturnable<FeatureFlagSet> cir){
    if((Object)this instanceof BundleItem)cir.setReturnValue(FeatureFlags.VANILLA_SET);
 }
}
