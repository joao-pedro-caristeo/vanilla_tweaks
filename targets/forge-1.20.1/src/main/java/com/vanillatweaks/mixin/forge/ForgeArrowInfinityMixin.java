package com.vanillatweaks.mixin.forge;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ArrowItem.class)
public abstract class ForgeArrowInfinityMixin {
 @Inject(method="isInfinite",at=@At("RETURN"),cancellable=true,remap=false)
 private void vt$infinity(ItemStack ammo,ItemStack bow,Player player,CallbackInfoReturnable<Boolean> cir){
    if(ServerConfig.UNIFIED_ENCHANTMENTS.get()&&ServerConfig.ALLOW_INFINITY_SPECIAL_ARROWS.get()&&EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS,bow)>0)cir.setReturnValue(true);
 }
}
