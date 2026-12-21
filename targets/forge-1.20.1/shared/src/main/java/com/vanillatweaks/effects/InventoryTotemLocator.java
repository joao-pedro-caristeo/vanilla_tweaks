package com.vanillatweaks.effects;
import com.vanillatweaks.compat.CuriosBundleTotemSupport;
import net.minecraft.nbt.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
public final class InventoryTotemLocator {
    public record Loan(ItemStack totem,ItemStack bundleStack,ListTag original){
        public void rollback(){bundleStack.getOrCreateTag().put("Items",original);}
    }
    public static Loan findInPlayerBundles(Player player){for(ItemStack stack:player.getInventory().items){Loan l=borrow(stack);if(l!=null)return l;}return null;}
    public static Loan findInCuriosBundles(Player player){for(ItemStack stack:CuriosBundleTotemSupport.equipped(player)){Loan l=borrow(stack);if(l!=null)return l;}return null;}
    private static Loan borrow(ItemStack bundle){
        if(!bundle.is(Items.BUNDLE)||!bundle.hasTag())return null;
        ListTag items=bundle.getTag().getList("Items",Tag.TAG_COMPOUND);
        for(int i=0;i<items.size();i++){
            ItemStack stack=ItemStack.of(items.getCompound(i));if(!stack.is(Items.TOTEM_OF_UNDYING))continue;
            ListTag original=items.copy();ItemStack totem=stack.copyWithCount(1);
            stack.shrink(1);if(stack.isEmpty())items.remove(i);else items.set(i,stack.save(new CompoundTag()));
            bundle.getOrCreateTag().put("Items",items);return new Loan(totem,bundle,original);
        }
        return null;
    }
}
