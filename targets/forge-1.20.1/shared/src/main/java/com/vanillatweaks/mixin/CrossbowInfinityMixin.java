package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(CrossbowItem.class)
public abstract class CrossbowInfinityMixin {
    @Shadow private static void addChargedProjectile(ItemStack weapon,ItemStack ammo){}
    @Inject(method="loadProjectile",at=@At("HEAD"),cancellable=true)
    private static void vt$infinity(LivingEntity shooter,ItemStack weapon,ItemStack ammo,boolean multishot,boolean creative,CallbackInfoReturnable<Boolean> cir){
        if(!ServerConfig.UNIFIED_ENCHANTMENTS.get()||!ServerConfig.ALLOW_INFINITY_CROSSBOW.get()||ammo.isEmpty()||!(ammo.getItem() instanceof ArrowItem)
                ||(!ammo.is(Items.ARROW)&&!ServerConfig.ALLOW_INFINITY_SPECIAL_ARROWS.get())||EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS,weapon)<=0)return;
        ItemStack projectile=ammo.copyWithCount(1);projectile.getOrCreateTag().putBoolean("VanillaTweaksInfinite",true);
        addChargedProjectile(weapon,projectile);cir.setReturnValue(true);
    }
    @Inject(method="getArrow",at=@At("RETURN"))
    private static void vt$arrow(Level level,LivingEntity shooter,ItemStack weapon,ItemStack ammo,CallbackInfoReturnable<AbstractArrow> cir){
        var arrow=cir.getReturnValue();
        if(ammo.hasTag()&&ammo.getTag().getBoolean("VanillaTweaksInfinite"))arrow.pickup=AbstractArrow.Pickup.CREATIVE_ONLY;
        if(ServerConfig.UNIFIED_ENCHANTMENTS.get()&&ServerConfig.ALLOW_POWER_CROSSBOW.get()){
            int power=EnchantmentHelper.getItemEnchantmentLevel(Enchantments.POWER_ARROWS,weapon);
            if(power>0)arrow.setBaseDamage(arrow.getBaseDamage()+power*.5+.5);
        }
        if(ServerConfig.UNIFIED_ENCHANTMENTS.get()&&ServerConfig.ALLOW_FLAME_CROSSBOW.get()&&EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FLAMING_ARROWS,weapon)>0)arrow.setSecondsOnFire(100);
    }
}
