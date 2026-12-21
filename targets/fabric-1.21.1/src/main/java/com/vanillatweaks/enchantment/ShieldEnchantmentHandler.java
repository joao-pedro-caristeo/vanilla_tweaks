package com.vanillatweaks.enchantment;
import com.vanillatweaks.VanillaTweaks;import com.vanillatweaks.config.ServerConfig;import net.minecraft.core.registries.Registries;import net.minecraft.server.level.ServerPlayer;import net.minecraft.world.entity.LivingEntity;import net.minecraft.world.item.ShieldItem;import net.minecraft.world.item.enchantment.EnchantmentHelper;import net.minecraft.world.item.enchantment.Enchantments;import com.vanillatweaks.fabric.Events.LivingShieldBlockEvent;
public final class ShieldEnchantmentHandler{
 public static void blocked(LivingShieldBlockEvent event){
  if(!event.getBlocked()||!event.getOriginalBlock()||!ServerConfig.UNIFIED_ENCHANTMENTS.get()||!ServerConfig.ALLOW_THORNS_SHIELD.get()||!(event.getEntity()instanceof ServerPlayer player)||!(player.getUseItem().getItem()instanceof ShieldItem)||event.getDamageSource().getDirectEntity()!=event.getDamageSource().getEntity()||!(event.getDamageSource().getEntity()instanceof LivingEntity attacker)||player.distanceToSqr(attacker)>25)return;
  var thorns=player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.THORNS);int level=EnchantmentHelper.getItemEnchantmentLevel(thorns,player.getUseItem());if(level<=0||player.getRandom().nextFloat()>=.15F*level)return;
  attacker.hurt(player.damageSources().thorns(player),1+player.getRandom().nextInt(4));event.setShieldDamage(event.shieldDamage()+1);
 }
 private ShieldEnchantmentHandler(){}
}
