package com.vanillatweaks.spyglass.client;
import com.vanillatweaks.compat.CuriosBundleTotemSupport;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
final class EquippedSpyglassLookup {
 static boolean hasSpyglass(LivingEntity entity){
    if(entity instanceof Player p){for(var item:p.getInventory().items)if(item.is(Items.SPYGLASS))return true;if(p.getOffhandItem().is(Items.SPYGLASS))return true;}
    return CuriosBundleTotemSupport.equipped(entity).stream().anyMatch(item->item.is(Items.SPYGLASS));
 }
}
