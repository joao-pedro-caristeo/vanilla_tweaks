package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(Item.class)
public abstract class AnimalArmorEnchantingMixin {
    @Inject(method="isEnchantable",at=@At("HEAD"),cancellable=true)
    private void vt$enchant(ItemStack stack,CallbackInfoReturnable<Boolean> cir){
        if((Object)this instanceof HorseArmorItem&&ServerConfig.MOUNT_IMPROVEMENTS.get()&&ServerConfig.HORSE_ARMOR_ENCHANTMENTS.get())cir.setReturnValue(!stack.isEnchanted());
    }
    @Inject(method="getEnchantmentValue",at=@At("HEAD"),cancellable=true)
    private void vt$value(CallbackInfoReturnable<Integer> cir){
        if((Object)this instanceof HorseArmorItem&&ServerConfig.MOUNT_IMPROVEMENTS.get()&&ServerConfig.HORSE_ARMOR_ENCHANTMENTS.get())cir.setReturnValue(10);
    }
}
