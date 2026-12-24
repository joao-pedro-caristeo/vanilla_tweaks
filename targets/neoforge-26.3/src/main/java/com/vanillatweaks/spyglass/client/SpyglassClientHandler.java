package com.vanillatweaks.spyglass.client;

import com.vanillatweaks.VanillaTweaks;
import com.vanillatweaks.config.ClientConfig;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = VanillaTweaks.MOD_ID, value = Dist.CLIENT)
public final class SpyglassClientHandler {
    private static final double VANILLA_ZOOM = 0.10;
    private static double zoomMultiplier = VANILLA_ZOOM;

    static void renderQuickScope(GuiGraphicsExtractor graphics, net.minecraft.client.DeltaTracker deltaTracker) {
        if (!isQuickScoping()) return;
        float size = Math.min(graphics.guiWidth(), graphics.guiHeight());
        float scale = 1.125F;
        int width = Mth.floor(size * Math.min((float) graphics.guiWidth() / size,
                (float) graphics.guiHeight() / size) * scale);
        int height = width;
        int left = (graphics.guiWidth() - width) / 2;
        int top = (graphics.guiHeight() - height) / 2;
        int right = left + width;
        int bottom = top + height;

        graphics.blit(RenderPipelines.GUI_TEXTURED, net.minecraft.resources.Identifier.withDefaultNamespace("textures/misc/spyglass_scope.png"), left, top, 0, 0, width, height, width, height);
        graphics.fill( 0, bottom, graphics.guiWidth(), graphics.guiHeight(), 0xFF000000);
        graphics.fill( 0, 0, graphics.guiWidth(), top, 0xFF000000);
        graphics.fill( 0, top, left, bottom, 0xFF000000);
        graphics.fill( right, top, graphics.guiWidth(), bottom, 0xFF000000);
    }

    @SubscribeEvent
    public static void adjustFov(ViewportEvent.ComputeFov event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (!enabled() || minecraft.player == null || !minecraft.options.getCameraType().isFirstPerson()) return;
        if (isQuickScoping()) event.setFOV((float)(event.getFOV() * zoomMultiplier));
        else if (minecraft.player.isScoping()) event.setFOV((float)(event.getFOV() * zoomMultiplier / VANILLA_ZOOM));
    }

    @SubscribeEvent
    public static void scrollZoom(InputEvent.MouseScrollingEvent event) {
        if (!isAnyScoping() || event.getScrollDeltaY() == 0) return;
        double minimum = ClientConfig.SPYGLASS_MINIMUM_FOV_MULTIPLIER.get();
        double maximum = ClientConfig.SPYGLASS_MAXIMUM_FOV_MULTIPLIER.get();
        double step = (maximum - minimum) / ClientConfig.SPYGLASS_ZOOM_STEPS.get();
        zoomMultiplier = Math.clamp(zoomMultiplier - Math.signum(event.getScrollDeltaY()) * step, minimum, maximum);
        event.setCanceled(true);
    }

    public static boolean isAnyScoping() {
        Minecraft minecraft = Minecraft.getInstance();
        return enabled() && minecraft.player != null && minecraft.options.getCameraType().isFirstPerson()
                && (minecraft.player.isScoping() || isQuickScoping());
    }

    private static boolean isQuickScoping() {
        Minecraft minecraft = Minecraft.getInstance();
        return enabled() && minecraft.player != null && minecraft.gui.screen() == null
                && minecraft.options.getCameraType().isFirstPerson()
                && !minecraft.player.isScoping()
                && SpyglassClientRegistration.QUICK_SPYGLASS.isDown()
                && EquippedSpyglassLookup.hasSpyglass(minecraft.player);
    }

    private static boolean enabled() {
        return ClientConfig.SPYGLASS_IMPROVEMENTS.get();
    }

    private SpyglassClientHandler() {}
}
