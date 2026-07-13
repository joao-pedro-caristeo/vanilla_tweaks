package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperWeaponDamageMixin {
    private static final ThreadLocal<Boolean> vanillatweaks$resolving=ThreadLocal.withInitial(()->false);
    @Inject(method="modifyDamage",at=@At("HEAD"),cancellable=true)
    private static void vanillatweaks$greatestDamageOnly(ServerLevel level, ItemStack tool, Entity target, DamageSource source,
                                                         float damage, CallbackInfoReturnable<Float> cir){
        if(vanillatweaks$resolving.get()||!ServerConfig.UNIFIED_ENCHANTMENTS.get()||!ServerConfig.ALLOW_COMBINED_WEAPON_DAMAGE.get())return;
        var registry=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemEnchantments original=tool.getOrDefault(DataComponents.ENCHANTMENTS,ItemEnchantments.EMPTY);
        Holder<Enchantment>[] group=new Holder[]{registry.getOrThrow(Enchantments.SHARPNESS),registry.getOrThrow(Enchantments.SMITE),registry.getOrThrow(Enchantments.BANE_OF_ARTHROPODS)};
        Holder<Enchantment> best=null;float bestValue=damage;int present=0;
        for(Holder<Enchantment> enchantment:group){int enchantLevel=original.getLevel(enchantment);if(enchantLevel<=0)continue;present++;MutableFloat candidate=new MutableFloat(damage);enchantment.value().modifyDamage(level,enchantLevel,tool,target,source,candidate);if(candidate.floatValue()>bestValue){bestValue=candidate.floatValue();best=enchantment;}}
        if(present<2)return;
        ItemEnchantments.Mutable filtered=new ItemEnchantments.Mutable(original);for(Holder<Enchantment> enchantment:group)if(enchantment!=best)filtered.set(enchantment,0);
        tool.set(DataComponents.ENCHANTMENTS,filtered.toImmutable().withTooltip(false));
        vanillatweaks$resolving.set(true);float result=EnchantmentHelper.modifyDamage(level,tool,target,source,damage);vanillatweaks$resolving.set(false);
        tool.set(DataComponents.ENCHANTMENTS,original);cir.setReturnValue(result);
    }
}
