package com.vanillatweaks.mixin;
import com.vanillatweaks.trim.TrimPotionContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Mixin(ItemStack.class)
public abstract class PotionItemMixin {
    @WrapMethod(method="finishUsingItem")
    private ItemStack vanillatweaks$drinkPotion(Level level, LivingEntity entity, Operation<ItemStack> original) {
        boolean potion = ((ItemStack)(Object)this).is(Items.POTION);
        if (potion) TrimPotionContext.enter();
        try { return original.call(level,entity); }
        finally { if (potion) TrimPotionContext.exit(); }
    }
}
