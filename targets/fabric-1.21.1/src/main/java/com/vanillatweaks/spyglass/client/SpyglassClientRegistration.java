package com.vanillatweaks.spyglass.client;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import org.lwjgl.glfw.GLFW;
public final class SpyglassClientRegistration {
    public static final KeyMapping QUICK_SPYGLASS=new KeyMapping("key.vanillatweaks.quick_spyglass",InputConstants.Type.KEYSYM,GLFW.GLFW_KEY_C,"key.categories.vanillatweaks");
    public static void register(){KeyBindingHelper.registerKeyBinding(QUICK_SPYGLASS);}
}