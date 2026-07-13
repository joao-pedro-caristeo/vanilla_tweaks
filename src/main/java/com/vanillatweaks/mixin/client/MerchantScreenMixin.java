package com.vanillatweaks.mixin.client;

import com.vanillatweaks.beacon.CycleVillagerTradesPayload;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MerchantMenu;
import net.neoforged.neoforge.network.PacketDistributor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;

@Mixin(MerchantScreen.class)
abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {
    @Unique private Button vanillatweaks$cycleButton;
    private MerchantScreenMixin() { super(null, null, null); }
    @Inject(method = "init", at = @At("TAIL"))
    private void vanillatweaks$addCycleButton(CallbackInfo ci) {
        vanillatweaks$cycleButton = addRenderableWidget(new vanillatweaks$LargeIconButton(
                leftPos + 252, topPos + 5, button -> PacketDistributor.sendToServer(CycleVillagerTradesPayload.INSTANCE)));
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void vanillatweaks$lockCycleButton(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (vanillatweaks$cycleButton != null) {
            boolean usedOffer = menu.getOffers().stream().anyMatch(offer -> offer.getUses() > 0);
            vanillatweaks$cycleButton.active = menu.getTraderXp() == 0 && !usedOffer;
        }
    }

    @Unique
    private static final class vanillatweaks$LargeIconButton extends Button {
        private vanillatweaks$LargeIconButton(int x, int y, OnPress onPress) {
            super(x, y, 18, 18, Component.literal("↻"), onPress, DEFAULT_NARRATION);
        }

        @Override
        public void renderString(GuiGraphics graphics, Font font, int color) {
            graphics.pose().pushPose();
            graphics.pose().translate(getX() + getWidth() / 2.0F, getY() + getHeight() / 2.0F, 0);
            graphics.pose().scale(3.0F, 3.0F, 1.0F);
            graphics.drawCenteredString(font, getMessage(), 0, -font.lineHeight / 2, color);
            graphics.pose().popPose();
        }
    }
}
