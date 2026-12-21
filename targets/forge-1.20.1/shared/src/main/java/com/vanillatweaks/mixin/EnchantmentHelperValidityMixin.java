package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperValidityMixin {
    @Inject(method="getItemEnchantmentLevel",at=@At("RETURN"),cancellable=true)
    private static void vt$level(Enchantment enchantment,ItemStack stack,CallbackInfoReturnable<Integer> cir){
        if(ServerConfig.UNIFIED_ENCHANTMENTS.get()&&cir.getReturnValue()>0&&!stack.is(Items.ENCHANTED_BOOK)&&!EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack,enchantment))cir.setReturnValue(0);
    }
    @ModifyVariable(method="runIterationOnItem",at=@At("HEAD"),argsOnly=true)
    private static ItemStack vt$filterEffects(ItemStack stack){
        if(!ServerConfig.UNIFIED_ENCHANTMENTS.get()||stack.isEmpty())return stack;
        var enchantments=new LinkedHashMap<>(EnchantmentHelper.getEnchantments(stack));
        if(!enchantments.keySet().removeIf(e->!EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack,e)))return stack;
        ItemStack copy=stack.copy();EnchantmentHelper.setEnchantments(enchantments,copy);return copy;
    }
}
