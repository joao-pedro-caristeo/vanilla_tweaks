package com.vanillatweaks.mixin;
import com.vanillatweaks.trim.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.util.RandomSource;
import java.util.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ItemStack.class)
public abstract class EnchantmentHelperDurabilityMixin {
    @Unique private Map<Enchantment,Integer> vt$original;
    @Inject(method="hurt",at=@At("HEAD"))
    private void vt$diamond(int damage,RandomSource random,ServerPlayer player,CallbackInfoReturnable<Boolean> cir){
        if(player==null||!TrimRules.material(TrimMaterials.DIAMOND))return;
        ItemStack stack=(ItemStack)(Object)this;
        boolean equipped=false;for(ItemStack armor:player.getArmorSlots())if(armor==stack)equipped=true;
        if(!equipped||ArmorTrim.getTrim(player.level().registryAccess(),stack).filter(t->t.material().is(TrimMaterials.DIAMOND)).isEmpty())return;
        int tier=TrimSynergyManager.get(player).materialTier(TrimMaterials.DIAMOND);if(tier==0)return;
        var original=EnchantmentHelper.getEnchantments(stack);
        int current=original.getOrDefault(Enchantments.UNBREAKING,0);int virtual=tier==2?Math.max(4,current):Math.min(4,current+1);
        if(virtual<=current)return;
        vt$original=new LinkedHashMap<>(original);
        var changed=new LinkedHashMap<>(original);changed.put(Enchantments.UNBREAKING,virtual);
        EnchantmentHelper.setEnchantments(changed,stack);
    }
    @Inject(method="hurt",at=@At("RETURN"))
    private void vt$restore(int damage,RandomSource random,ServerPlayer player,CallbackInfoReturnable<Boolean> cir){
        if(vt$original!=null){EnchantmentHelper.setEnchantments(vt$original,(ItemStack)(Object)this);vt$original=null;}
    }
}
