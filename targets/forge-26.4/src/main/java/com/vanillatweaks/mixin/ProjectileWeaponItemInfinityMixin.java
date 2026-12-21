package com.vanillatweaks.mixin;
import com.vanillatweaks.config.ServerConfig;import com.vanillatweaks.tags.EnchantmentTags;import net.minecraft.core.component.DataComponents;import net.minecraft.core.registries.Registries;import net.minecraft.server.level.ServerLevel;import net.minecraft.util.Unit;import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.*;import net.minecraft.world.item.enchantment.EnchantmentHelper;import net.minecraft.world.item.enchantment.Enchantments;import org.spongepowered.asm.mixin.Mixin;import org.spongepowered.asm.mixin.injection.At;import org.spongepowered.asm.mixin.injection.Inject;import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponItemInfinityMixin{
 @Inject(method="useAmmo",at=@At("HEAD"),cancellable=true)
 private static void vanillatweaks$specialInfinity(ItemStack weapon,ItemStack ammo,LivingEntity shooter,boolean intangible,CallbackInfoReturnable<ItemStack>cir){
  if(!ServerConfig.UNIFIED_ENCHANTMENTS.get()||!ServerConfig.ALLOW_INFINITY_SPECIAL_ARROWS.get()||ammo.isEmpty()||ammo.is(EnchantmentTags.INFINITY_EXCLUDED_AMMO)||(!(ammo.getItem()instanceof ArrowItem)&&!ammo.is(EnchantmentTags.INFINITY_SUPPORTED_AMMO))||!(shooter.level()instanceof ServerLevel level))return;
  if(weapon.getItem()instanceof CrossbowItem&&!ServerConfig.ALLOW_INFINITY_CROSSBOW.get())return;
  var infinity=level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.INFINITY);if(EnchantmentHelper.getItemEnchantmentLevel(infinity,weapon)<=0)return;
  ItemStack projectile=ammo.copyWithCount(1);projectile.set(DataComponents.INTANGIBLE_PROJECTILE, Unit.INSTANCE);cir.setReturnValue(projectile);
 }
}
