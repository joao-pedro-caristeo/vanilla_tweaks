package com.vanillatweaks.spyglass.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vanillatweaks.VanillaTweaks;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.sdl.SDLScancode;
import net.minecraft.resources.Identifier;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID, value = Dist.CLIENT)
public final class SpyglassClientRegistration {
    public static final KeyMapping QUICK_SPYGLASS = new KeyMapping(
            "key.vanillatweaks.quick_spyglass", KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYBOARD, SDLScancode.SDL_SCANCODE_C, new KeyMapping.Category(Identifier.fromNamespaceAndPath("vanillatweaks", "keys")));
    private static final Identifier QUICK_SCOPE_LAYER =
            Identifier.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "quick_spyglass_scope");

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(QUICK_SPYGLASS);
    }

    @SubscribeEvent
    public static void registerLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.CAMERA_OVERLAYS, QUICK_SCOPE_LAYER, SpyglassClientHandler::renderQuickScope);
    }

    private SpyglassClientRegistration() {}
}
