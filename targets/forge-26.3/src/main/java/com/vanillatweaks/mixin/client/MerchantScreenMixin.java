package com.vanillatweaks.mixin.client;

import com.vanillatweaks.beacon.CycleVillagerTradesPayload;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.MerchantScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MerchantMenu;
import com.vanillatweaks.beacon.DirectionalBeaconNetworking;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;

@Mixin(MerchantScreen.class)
abstract class MerchantScreenMixin extends AbstractContainerScreen<MerchantMenu> {
    @Unique private Button vanillatweaks$cycleButton;
    private MerchantScreenMixin() { super(null, null, null); }
    @Override
    protected void init() {
        super.init();
        vanillatweaks$cycleButton = addRenderableWidget(new vanillatweaks$LargeIconButton(
                leftPos + 252, topPos + 5, button -> DirectionalBeaconNetworking.send(CycleVillagerTradesPayload.INSTANCE)));
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void vanillatweaks$repositionCycleButton(CallbackInfo ci) {
        if (vanillatweaks$cycleButton != null) {
            vanillatweaks$cycleButton.setPosition(leftPos + 252, topPos + 5);
        }
    }

    @Inject(method = "extractContents", at = @At("HEAD"))
    private void vanillatweaks$lockCycleButton(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta, CallbackInfo ci) {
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
        protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
            this.extractDefaultSprite(graphics);
            Font font = net.minecraft.client.Minecraft.getInstance().font;
            int color = active ? 0xFFFFFFFF : 0xFFA0A0A0;
            graphics.pose().pushMatrix();
            graphics.pose().translate(getX() + getWidth() / 2.0F, getY() + getHeight() / 2.0F);
            graphics.pose().scale(3.0F, 3.0F);
            graphics.centeredText(font, getMessage(), 0, -font.lineHeight / 2, color);
            graphics.pose().popMatrix();
        }
    }
}
