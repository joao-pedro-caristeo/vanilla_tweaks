package com.vanillatweaks.spyglass.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import org.lwjgl.glfw.GLFW;
import net.minecraft.resources.Identifier;
public final class SpyglassClientRegistration {
    public static final KeyMapping QUICK_SPYGLASS=new KeyMapping("key.vanillatweaks.quick_spyglass",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_C,new KeyMapping.Category(Identifier.fromNamespaceAndPath("vanillatweaks","keys")));
    public static void register(){KeyMappingHelper.registerKeyMapping(QUICK_SPYGLASS);}
}