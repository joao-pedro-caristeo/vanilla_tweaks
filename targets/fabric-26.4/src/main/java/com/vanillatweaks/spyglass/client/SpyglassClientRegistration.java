package com.vanillatweaks.spyglass.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.lwjgl.sdl.SDLScancode;
import net.minecraft.resources.Identifier;
public final class SpyglassClientRegistration {
    public static final KeyMapping QUICK_SPYGLASS=new KeyMapping("key.vanillatweaks.quick_spyglass",InputConstants.Type.KEYBOARD,SDLScancode.SDL_SCANCODE_C,new KeyMapping.Category(Identifier.fromNamespaceAndPath("vanillatweaks","keys")));
    public static void register(){KeyMappingHelper.registerKeyMapping(QUICK_SPYGLASS);}
}