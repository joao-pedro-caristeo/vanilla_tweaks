package com.vanillatweaks.mixin;

import com.vanillatweaks.trim.TrimRules;
import com.vanillatweaks.trim.TrimSynergyManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.trim.TrimMaterials;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperDurabilityMixin {
    private static final ThreadLocal<ItemEnchantments> vanillatweaks$original = new ThreadLocal<>();

    @Inject(method = "processDurabilityChange", at = @At("HEAD"))
    private static void vanillatweaks$virtualDiamondUnbreaking(ServerLevel level, ItemStack stack, int damage,
                                                               CallbackInfoReturnable<Integer> cir) {
        var trim = stack.get(DataComponents.TRIM);
        if (trim == null || !trim.material().is(TrimMaterials.DIAMOND) || !TrimRules.material(TrimMaterials.DIAMOND)) return;
        for (var player : level.players()) {
            boolean equipped = false;
            for (ItemStack armor : java.util.List.of(player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD), player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST), player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.LEGS), player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET))) if (armor == stack) { equipped = true; break; }
            if (!equipped) continue;
            int tier = TrimSynergyManager.get(player).materialTier(TrimMaterials.DIAMOND);
            if (tier == 0) return;
            var unbreaking = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.UNBREAKING);
            ItemEnchantments original = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
            int current = original.getLevel(unbreaking);
            int virtual = tier == 2 ? Math.max(4, current) : Math.min(4, current + 1);
            if (virtual == current) return;
            vanillatweaks$original.set(original);
            ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(original);
            mutable.set(unbreaking, virtual);
            stack.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
            return;
        }
    }

    @Inject(method = "processDurabilityChange", at = @At("RETURN"))
    private static void vanillatweaks$restoreEnchantments(ServerLevel level, ItemStack stack, int damage,
                                                          CallbackInfoReturnable<Integer> cir) {
        ItemEnchantments original = vanillatweaks$original.get();
        if (original != null) {
            stack.set(DataComponents.ENCHANTMENTS, original);
            vanillatweaks$original.remove();
        }
    }
}
