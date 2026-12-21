package com.vanillatweaks.compat;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
/** Optional Curios integration: inspect the equipped non-cosmetic stacks directly. */
public final class CuriosBundleTotemSupport {
    public static List<ItemStack> getEquippedCurios(LivingEntity entity) {
        if (!net.neoforged.fml.ModList.get().isLoaded("curios")) return List.of();
        try {
            var api = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            var inventory = (Optional<?>) api.getMethod("getCuriosInventory", LivingEntity.class).invoke(null, entity);
            if (inventory.isEmpty()) return List.of();
            var inventoryType = Class.forName("top.theillusivec4.curios.api.type.capability.ICuriosItemHandler");
            var stacksType = Class.forName("top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler");
            var dynamicType = Class.forName("top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler");
            var curios = (Map<?, ?>) inventoryType.getMethod("getCurios").invoke(inventory.get());
            List<ItemStack> result = new ArrayList<>();
            for (Object entry : curios.values()) {
                Object stacks = stacksType.getMethod("getStacks").invoke(entry);
                int count = (int) dynamicType.getMethod("getSlots").invoke(stacks);
                for (int i=0;i<count;i++) result.add((ItemStack) dynamicType.getMethod("getStackInSlot", int.class).invoke(stacks, i));
            }
            return result;
        } catch (ReflectiveOperationException | LinkageError e) {
            com.mojang.logging.LogUtils.getLogger().debug("Curios integration unavailable", e);
            return List.of();
        }
    }
    private CuriosBundleTotemSupport() {}
}
