package com.vanillatweaks.compat;

import com.mojang.logging.LogUtils;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.Optional;

/**
 * Optional, reflection-only bridge to Curios. Vanilla Tweaks never depends on the Curios jar at
 * compile or runtime: {@link ModList#isLoaded(String)} gates every call, and any reflective
 * failure is swallowed and logged at debug level, never thrown. On a dedicated server without
 * Curios installed this class simply always returns {@link Optional#empty()}.
 */
public final class CuriosBundleTotemSupport {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final boolean CURIOS_LOADED = ModList.get().isLoaded("curios");

    /** Returns the player's combined equipped-curios item handler, if Curios is installed and the player has one. */
    public static Optional<IItemHandlerModifiable> getEquippedCurios(LivingEntity entity) {
        if (!CURIOS_LOADED) return Optional.empty();
        try {
            Class<?> apiClass = Class.forName("top.theillusivec4.curios.api.CuriosApi");
            Method getCuriosInventory = apiClass.getMethod("getCuriosInventory", LivingEntity.class);
            Optional<?> handlerOptional = (Optional<?>) getCuriosInventory.invoke(null, entity);
            if (handlerOptional.isEmpty()) return Optional.empty();

            Object handler = handlerOptional.get();
            Method getEquippedCurios = handler.getClass().getMethod("getEquippedCurios");
            Object equipped = getEquippedCurios.invoke(handler);
            return equipped instanceof IItemHandlerModifiable modifiable ? Optional.of(modifiable) : Optional.empty();
        } catch (Throwable t) {
            LOGGER.debug("Vanilla Tweaks: Curios integration unavailable for this call", t);
            return Optional.empty();
        }
    }

    private CuriosBundleTotemSupport() {}
}
