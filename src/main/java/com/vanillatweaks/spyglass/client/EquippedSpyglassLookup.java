package com.vanillatweaks.spyglass.client;

import com.mojang.logging.LogUtils;
import com.vanillatweaks.compat.CuriosBundleTotemSupport;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.ItemAbilities;
import org.slf4j.Logger;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Optional equipment-slot bridges. Reflection keeps every supported API an optional dependency. */
final class EquippedSpyglassLookup {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static LivingEntity cachedEntity;
    private static int cachedTick = Integer.MIN_VALUE;
    private static boolean cachedResult;

    static boolean hasSpyglass(LivingEntity entity) {
        if (entity == cachedEntity && entity.tickCount == cachedTick) return cachedResult;
        cachedEntity = entity;
        cachedTick = entity.tickCount;
        cachedResult = findSpyglass(entity);
        return cachedResult;
    }

    private static boolean findSpyglass(LivingEntity entity) {
        if (entity instanceof net.minecraft.world.entity.player.Player player
                && player.getInventory().contains(EquippedSpyglassLookup::isSpyglass)) return true;

        var curios = CuriosBundleTotemSupport.getEquippedCurios(entity);
        if (curios.isPresent()) {
            for (int slot = 0; slot < curios.get().getSlots(); slot++) {
                if (isSpyglass(curios.get().getStackInSlot(slot))) return true;
            }
        }
        return findThroughApi("accessories", "io.wispforest.accessories.api.AccessoriesCapability", "get", entity)
                || findThroughApi("trinkets", "dev.emi.trinkets.api.TrinketsApi", "getTrinketComponent", entity);
    }

    private static boolean findThroughApi(String modId, String className, String factoryName, LivingEntity entity) {
        if (!ModList.get().isLoaded(modId)) return false;
        try {
            Class<?> api = Class.forName(className);
            Method factory = api.getMethod(factoryName, LivingEntity.class);
            Object capability = unwrap(factory.invoke(null, entity));
            if (capability == null) return false;
            Object equipped = capability.getClass().getMethod("getAllEquipped").invoke(capability);
            Set<Object> visited = Collections.newSetFromMap(new IdentityHashMap<>());
            return containsSpyglass(equipped, visited, 0);
        } catch (Throwable error) {
            LOGGER.debug("Vanilla Tweaks: {} spyglass-slot integration unavailable for this call", modId, error);
            return false;
        }
    }

    private static Object unwrap(Object value) {
        return value instanceof Optional<?> optional ? optional.orElse(null) : value;
    }

    private static boolean containsSpyglass(Object value, Set<Object> visited, int depth) throws ReflectiveOperationException {
        value = unwrap(value);
        if (value == null || depth > 5) return false;
        if (value instanceof ItemStack stack) return isSpyglass(stack);
        if (!visited.add(value)) return false;
        if (value instanceof Map<?, ?> map) {
            for (Object entry : map.values()) if (containsSpyglass(entry, visited, depth + 1)) return true;
            return false;
        }
        if (value instanceof Iterable<?> iterable) {
            for (Object entry : iterable) if (containsSpyglass(entry, visited, depth + 1)) return true;
            return false;
        }
        if (value.getClass().isArray()) {
            for (int i = 0; i < Array.getLength(value); i++)
                if (containsSpyglass(Array.get(value, i), visited, depth + 1)) return true;
            return false;
        }
        for (String accessor : new String[]{"stack", "getSecond", "getStack"}) {
            try {
                return containsSpyglass(value.getClass().getMethod(accessor).invoke(value), visited, depth + 1);
            } catch (NoSuchMethodException ignored) {
                // The slot reference belongs to another supported API; try its next known accessor.
            }
        }
        return false;
    }

    private static boolean isSpyglass(ItemStack stack) {
        return !stack.isEmpty() && stack.canPerformAction(ItemAbilities.SPYGLASS_SCOPE);
    }

    private EquippedSpyglassLookup() {}
}
