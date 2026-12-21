package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(BundleItem.class)
public abstract class BundleContentsMixin {
    @Inject(method="getWeight",at=@At("HEAD"),cancellable=true)
    private static void vt$weight(ItemStack stack,CallbackInfoReturnable<Integer> cir){if(ServerConfig.BUNDLE_TOTEM_STORAGE.get()&&stack.is(Items.TOTEM_OF_UNDYING))cir.setReturnValue(16);}
}
