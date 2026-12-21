package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.entity.MobType;
import java.util.Set;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperWeaponDamageMixin {
    @Inject(method="getDamageBonus",at=@At("HEAD"),cancellable=true)
    private static void vt$damage(ItemStack stack,MobType type,CallbackInfoReturnable<Float> cir){
        if(!ServerConfig.UNIFIED_ENCHANTMENTS.get()||!ServerConfig.ALLOW_COMBINED_WEAPON_DAMAGE.get())return;
        Set<Enchantment> group=Set.of(Enchantments.SHARPNESS,Enchantments.SMITE,Enchantments.BANE_OF_ARTHROPODS);
        float best=0,other=0;
        for(var e:EnchantmentHelper.getEnchantments(stack).entrySet()) {
            if(!EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack,e.getKey()))continue;
            float damage=e.getKey().getDamageBonus(e.getValue(),type);
            if(group.contains(e.getKey()))best=Math.max(best,damage);else other+=damage;
        }
        cir.setReturnValue(best+other);
    }
}
