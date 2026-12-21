package com.vanillatweaks.spyglass.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.toolmode.client.ToolModeKeyMappings;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.gui.overlay.ForgeLayeredDraw;
import net.minecraftforge.client.settings.KeyConflictContext;

public final class SpyglassClientRegistration {
    public static final KeyMapping QUICK_SPYGLASS = new KeyMapping("key.vanillatweaks.quick_spyglass",
            KeyConflictContext.IN_GAME, InputConstants.Type.KEYBOARD.getOrCreate(InputConstants.KEY_C), ToolModeKeyMappings.CATEGORY, 0);
    private static final Identifier QUICK_SCOPE_LAYER = Identifier.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "quick_spyglass_scope");

    public static void registerKeys(RegisterKeyMappingsEvent event) { event.register(QUICK_SPYGLASS); }
    public static void registerLayers(AddGuiOverlayLayersEvent event) {
        event.getLayeredDraw().add(QUICK_SCOPE_LAYER, SpyglassClientHandler::renderQuickScope);
        event.getLayeredDraw().addConditionTo(ForgeLayeredDraw.PRE_SLEEP_STACK, ForgeLayeredDraw.CROSSHAIR,
                () -> !SpyglassClientHandler.isAnyScoping());
    }
    private SpyglassClientRegistration() {}
}
