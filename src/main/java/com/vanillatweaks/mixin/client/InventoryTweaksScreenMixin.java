package com.vanillatweaks.mixin.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Mixin(AbstractContainerScreen.class)
abstract class InventoryTweaksScreenMixin extends Screen {
    @Shadow protected Slot hoveredSlot;
    @Shadow protected abstract void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type);
    @Unique private Slot vanillatweaks$lastSweptSlot;
    @Unique private Slot vanillatweaks$lastBundleDragSlot;

    protected InventoryTweaksScreenMixin(Component title) { super(title); }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$enhancedClick(double x, double y, int button, CallbackInfoReturnable<Boolean> cir) {
        Slot slot = hoveredSlot;
        if (slot == null || !slot.hasItem()) return;
        if (button == 0 && hasShiftDown() && !hasControlDown()) {
            // Vanilla handles the initial shift-click. Remember its slot so the
            // drag handler starts with the next slot crossed by the cursor.
            vanillatweaks$lastSweptSlot = slot;
        }
        if (button == 2 && !hasShiftDown() && !hasControlDown()) {
            vanillatweaks$sort(slot);
            cir.setReturnValue(true);
        } else if (button == 0 && hasControlDown() && hasShiftDown()) {
            if (vanillatweaks$moveAllMatching(slot)) cir.setReturnValue(true);
        } else if (button == 0 && hasControlDown()) {
            if (vanillatweaks$moveOne(slot)) cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void vanillatweaks$bundleDrag(double mouseX, double mouseY, int button, double dragX, double dragY,
                                          CallbackInfoReturnable<Boolean> cir) {
        var menu = ((AbstractContainerScreen<?>)(Object)this).getMenu();
        if (button == 0 && hasShiftDown() && !hasControlDown() && menu.getCarried().isEmpty()) {
            if (hoveredSlot != null && hoveredSlot != vanillatweaks$lastSweptSlot && hoveredSlot.hasItem()) {
                slotClicked(hoveredSlot, hoveredSlot.index, 0, ClickType.QUICK_MOVE);
                vanillatweaks$lastSweptSlot = hoveredSlot;
            }
            cir.setReturnValue(true);
            return;
        }
        if (!menu.getCarried().is(Items.BUNDLE)) {
            vanillatweaks$lastBundleDragSlot = null;
            return;
        }
        if (hoveredSlot != null && hoveredSlot != vanillatweaks$lastBundleDragSlot) {
            slotClicked(hoveredSlot, hoveredSlot.index, button == 1 ? 1 : 0, ClickType.PICKUP);
            vanillatweaks$lastBundleDragSlot = hoveredSlot;
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void vanillatweaks$finishSweep(double mouseX, double mouseY, int button,
                                           CallbackInfoReturnable<Boolean> cir) {
        if (button == 0) vanillatweaks$lastSweptSlot = null;
        vanillatweaks$lastBundleDragSlot = null;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (hoveredSlot == null || scrollY == 0) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        if (scrollY < 0 && hoveredSlot.hasItem()) {
            return vanillatweaks$moveOne(hoveredSlot);
        }
        if (scrollY > 0) {
            ItemStack target = hoveredSlot.getItem();
            for (Slot candidate : ((AbstractContainerScreen<?>)(Object)this).getMenu().slots) {
                if (candidate.container != hoveredSlot.container && candidate.hasItem()
                        && (target.isEmpty() || ItemStack.isSameItemSameComponents(candidate.getItem(), target))) {
                    return vanillatweaks$moveOne(candidate);
                }
            }
        }
        return false;
    }

    @Unique private boolean vanillatweaks$moveOne(Slot source) {
        var menu = ((AbstractContainerScreen<?>)(Object)this).getMenu();
        if (!menu.getCarried().isEmpty()) return false;
        ItemStack stack = source.getItem();
        if (stack.isEmpty()) return false;
        Slot destination = null;
        for (Slot candidate : ((AbstractContainerScreen<?>)(Object)this).getMenu().slots) {
            if (candidate.container == source.container || !candidate.mayPlace(stack)) continue;
            if (candidate.hasItem() && ItemStack.isSameItemSameComponents(candidate.getItem(), stack)
                    && candidate.getItem().getCount() < candidate.getMaxStackSize(stack)) { destination = candidate; break; }
            if (destination == null && !candidate.hasItem()) destination = candidate;
        }
        if (destination == null) return false;
        slotClicked(source, source.index, 0, ClickType.PICKUP);
        slotClicked(destination, destination.index, 1, ClickType.PICKUP);
        slotClicked(source, source.index, 0, ClickType.PICKUP);
        return true;
    }

    @Unique private boolean vanillatweaks$moveAllMatching(Slot source) {
        var menu = ((AbstractContainerScreen<?>)(Object)this).getMenu();
        if (!menu.getCarried().isEmpty() || !source.hasItem()) return false;
        ItemStack match = source.getItem().copy();
        Object sourceContainer = source.container;
        List<Slot> matching = new ArrayList<>();
        for (Slot candidate : menu.slots) {
            if (candidate.container == sourceContainer && candidate.hasItem()
                    && ItemStack.isSameItemSameComponents(candidate.getItem(), match)) {
                matching.add(candidate);
            }
        }
        for (Slot candidate : matching) {
            if (candidate.hasItem()) slotClicked(candidate, candidate.index, 0, ClickType.QUICK_MOVE);
        }
        return !matching.isEmpty();
    }

    @Unique private void vanillatweaks$sort(Slot anchor) {
        List<Slot> slots = new ArrayList<>();
        for (Slot slot : ((AbstractContainerScreen<?>)(Object)this).getMenu().slots)
            if (slot.container == anchor.container && slot.mayPickup(Minecraft.getInstance().player)) slots.add(slot);
        List<ItemStack> desired = slots.stream().map(s -> s.getItem().copy()).sorted(Comparator
                .comparing((ItemStack s) -> s.isEmpty())
                .thenComparing(s -> s.isEmpty() ? "" : BuiltInRegistries.ITEM.getKey(s.getItem()).toString())
                .thenComparingInt(ItemStack::getCount).reversed()).toList();
        for (int i = 0; i < slots.size(); i++) {
            if (ItemStack.matches(slots.get(i).getItem(), desired.get(i))) continue;
            for (int j = i + 1; j < slots.size(); j++) {
                if (ItemStack.matches(slots.get(j).getItem(), desired.get(i))) {
                    slotClicked(slots.get(i), slots.get(i).index, 0, ClickType.PICKUP);
                    slotClicked(slots.get(j), slots.get(j).index, 0, ClickType.PICKUP);
                    slotClicked(slots.get(i), slots.get(i).index, 0, ClickType.PICKUP);
                    break;
                }
            }
        }
    }
}
