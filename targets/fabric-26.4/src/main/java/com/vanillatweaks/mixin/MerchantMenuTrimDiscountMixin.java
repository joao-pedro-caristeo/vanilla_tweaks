package com.vanillatweaks.mixin;

import com.vanillatweaks.trim.TrimRules;
import com.vanillatweaks.trim.TrimSynergyManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MerchantMenu;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.trading.Merchant;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.IdentityHashMap;
import java.util.Map;

@Mixin(MerchantMenu.class)
public abstract class MerchantMenuTrimDiscountMixin {
    @Unique private final Map<MerchantOffer, Integer> vanillatweaks$originalPrices = new IdentityHashMap<>();

    @Inject(method = "<init>(ILnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/world/item/trading/Merchant;)V", at = @At("RETURN"))
    private void vanillatweaks$applyEmeraldDiscount(int id, Inventory inventory, Merchant merchant, CallbackInfo ci) {
        if (!(inventory.player instanceof ServerPlayer player) || !TrimRules.material(TrimMaterials.EMERALD)) return;
        int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.EMERALD);
        if (tier == 0) return;
        double discount = tier == 2 ? .10 : .05;
        for (MerchantOffer offer : merchant.getOffers()) {
            vanillatweaks$originalPrices.put(offer, offer.getSpecialPriceDiff());
            int extra = Math.max(1, (int)Math.ceil(offer.getBaseCostA().getCount() * discount));
            offer.addToSpecialPriceDiff(-extra);
        }
    }

    @Inject(method = "removed", at = @At("HEAD"))
    private void vanillatweaks$restorePrices(Player player, CallbackInfo ci) {
        vanillatweaks$originalPrices.forEach(MerchantOffer::setSpecialPriceDiff);
        vanillatweaks$originalPrices.clear();
    }
}
