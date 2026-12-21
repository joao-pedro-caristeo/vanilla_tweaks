package com.vanillatweaks.mixin;

import com.vanillatweaks.config.ServerConfig;
import com.vanillatweaks.enchantment.EnchantmentCompatibilityRegistry;
import net.minecraft.core.Holder;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Shadow @Final private DataSlot cost;

    protected AnvilMenuMixin(MenuType<?> type, int containerId, Inventory inventory, ContainerLevelAccess access) {
        super(type, containerId, inventory, access, net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition.create().withSlot(0, 27, 47, stack -> true).withSlot(1, 76, 47, stack -> true).withResultSlot(2, 134, 47).build());
    }

    @Redirect(method="createResult",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/enchantment/Enchantment;areCompatible(Lnet/minecraft/core/Holder;Lnet/minecraft/core/Holder;)Z"))
    private static boolean vanillatweaks$compatibility(Holder<Enchantment>a,Holder<Enchantment>b){return EnchantmentCompatibilityRegistry.compatible(a,b);}
    @Redirect(method="createResult",at=@At(value="INVOKE",target="Lnet/minecraft/world/item/enchantment/Enchantment;canEnchant(Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean vanillatweaks$itemSupport(Enchantment enchantment,ItemStack stack){
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(inputSlots.getItem(1)).entrySet()) {
            if (entry.getKey().value() == enchantment) return EnchantmentCompatibilityRegistry.supports(stack, entry.getKey(), enchantment.canEnchant(stack));
        }
        return enchantment.canEnchant(stack);
    }

    /**
     * NeoForge keeps vanilla's Creative-mode override after supportsEnchantment(). Validate the
     * actual right input at every return so invalid books/items cannot create an output even in
     * Creative, while invalid enchantments already stored on the left item remain untouched.
     */
    @Inject(method = "createResult", at = @At("RETURN"))
    private void vanillatweaks$rejectInvalidIncomingEnchantments(CallbackInfo callback) {
        ItemStack target = inputSlots.getItem(0);
        ItemStack addition = inputSlots.getItem(1);
        if (target.isEmpty() || addition.isEmpty()) return;
        for (var entry : EnchantmentHelper.getEnchantmentsForCrafting(addition).entrySet()) {
            if (!EnchantmentCompatibilityRegistry.isEnchantmentValidForItem(target, entry.getKey())) {
                resultSlots.setItem(0, ItemStack.EMPTY);
                cost.set(0);
                return;
            }
        }
    }
    @ModifyConstant(method="createResult",constant=@Constant(intValue=40,ordinal=1))
    private int vanillatweaks$renameCap(int original){return cap(original);}
    @ModifyConstant(method="createResult",constant=@Constant(intValue=40,ordinal=2))
    private int vanillatweaks$operationCap(int original){return cap(original);}
    private static int cap(int original){return ServerConfig.UNIFIED_ENCHANTMENTS.get()&&ServerConfig.REMOVE_ANVIL_TOO_EXPENSIVE.get()?ServerConfig.MAXIMUM_ANVIL_COST.get():original;}
}
