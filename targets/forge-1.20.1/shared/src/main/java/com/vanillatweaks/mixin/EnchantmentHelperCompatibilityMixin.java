package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperCompatibilityMixin {
    @Inject(method="filterCompatibleEnchantments",at=@At("HEAD"),cancellable=true)
    private static void vt$filter(List<EnchantmentInstance> candidates,EnchantmentInstance selected,CallbackInfo ci){
        if(!ServerConfig.UNIFIED_ENCHANTMENTS.get())return;
        candidates.removeIf(c->c.enchantment==selected.enchantment||!EnchantmentCompatibilityRegistry.compatible(selected.enchantment,c.enchantment));ci.cancel();
    }
    @Inject(method="isEnchantmentCompatible",at=@At("HEAD"),cancellable=true)
    private static void vt$compatible(Collection<Enchantment> current,Enchantment candidate,CallbackInfoReturnable<Boolean> cir){
        if(ServerConfig.UNIFIED_ENCHANTMENTS.get())cir.setReturnValue(current.stream().allMatch(e->e!=candidate&&EnchantmentCompatibilityRegistry.compatible(e,candidate)));
    }
    @Inject(method="getAvailableEnchantmentResults",at=@At("RETURN"))
    private static void vt$table(int level,ItemStack stack,boolean treasure,CallbackInfoReturnable<List<EnchantmentInstance>> cir){
        if(!ServerConfig.UNIFIED_ENCHANTMENTS.get()||stack.is(Items.BOOK))return;
        List<EnchantmentInstance> results=cir.getReturnValue();
        results.removeIf(r->!EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack,r.enchantment));
        for(Enchantment e:BuiltInRegistries.ENCHANTMENT){
            if(!e.isDiscoverable()||e.isTreasureOnly()&&!treasure||!EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack,e)||results.stream().anyMatch(r->r.enchantment==e))continue;
            for(int n=e.getMaxLevel();n>=e.getMinLevel();n--)if(level>=e.getMinCost(n)&&level<=e.getMaxCost(n)){
                results.add(new EnchantmentInstance(e,n));break;
            }
        }
    }
}
