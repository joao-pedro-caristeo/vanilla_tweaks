package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(BowItem.class)
public abstract class ProjectileWeaponItemInfinityMixin {
    @Redirect(method="releaseUsing",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"),require=0)
    private boolean vt$infinite(ItemStack ammo,Item item,ItemStack weapon,Level level,LivingEntity shooter,int remaining){
        return ammo.is(item)||item==Items.ARROW && ServerConfig.UNIFIED_ENCHANTMENTS.get()&&ServerConfig.ALLOW_INFINITY_SPECIAL_ARROWS.get()
                && ammo.getItem() instanceof ArrowItem&&EnchantmentHelper.getItemEnchantmentLevel(Enchantments.INFINITY_ARROWS,weapon)>0;
    }
}
