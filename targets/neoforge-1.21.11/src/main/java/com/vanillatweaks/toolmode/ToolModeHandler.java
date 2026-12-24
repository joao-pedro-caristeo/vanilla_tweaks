package com.vanillatweaks.toolmode;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import com.vanillatweaks.trim.TrimRules;
import com.vanillatweaks.trim.TrimSynergyManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID)
public final class ToolModeHandler {
    public static boolean hasBoth(ServerPlayer player, ItemStack stack) {
        if (!EnchantmentCompatibilityRegistry.isMiningDropModeItem(stack)) return false;
        var registry=player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var silk = registry.getOrThrow(Enchantments.SILK_TOUCH);
        var fortune = registry.getOrThrow(Enchantments.FORTUNE);
        return EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, silk)
                && EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(stack, fortune)
                && EnchantmentHelper.getItemEnchantmentLevel(silk,stack)>0
                && EnchantmentHelper.getItemEnchantmentLevel(fortune,stack)>0;
    }
    public static ToolMode mode(ItemStack stack){return stack.getOrDefault(ModDataComponents.TOOL_MODE.get(),
            ServerConfig.DEFAULT_SILK_FORTUNE_MODE.get());}
    public static int effectiveFortune(ServerPlayer player,ItemStack stack){
        var fortune=player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
        int base=EnchantmentHelper.getItemEnchantmentLevel(fortune,stack);
        if(TrimRules.material(TrimMaterials.EMERALD)){
            int tier=TrimSynergyManager.get(player).materialTier(TrimMaterials.EMERALD);
            if(tier==1)base=Math.min(3,base+1); else if(tier==2)base=Math.min(4,base+1);
        }
        return Math.min(4,base);
    }
    public static void toggle(ServerPlayer player,ItemStack stack){
        if(!ServerConfig.UNIFIED_ENCHANTMENTS.get()||!ServerConfig.ALLOW_FORTUNE_SILK_TOUCH.get()||!hasBoth(player,stack))return;
        ToolMode next=mode(stack).toggle();
        stack.set(ModDataComponents.TOOL_MODE.get(),next);
        int fortune=effectiveFortune(player,stack);
        player.displayClientMessage(next==ToolMode.SILK_TOUCH?Component.translatable("message.vanillatweaks.tool_mode.silk"):
                Component.translatable("message.vanillatweaks.tool_mode.fortune",fortune), true);
        player.getInventory().setChanged();
    }
    @SubscribeEvent public static void swap(LivingSwapItemsEvent.Hands event){
        if(event.getEntity() instanceof ServerPlayer player&&player.isShiftKeyDown()&&hasBoth(player,player.getMainHandItem())){
            event.setCanceled(true); toggle(player,player.getMainHandItem());
        }
    }
    private ToolModeHandler(){}
}
