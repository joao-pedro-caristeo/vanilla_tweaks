package com.vanillatweaks.beacon;

import com.vanillatweaks.VanillaTweaks;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.network.CustomPayloadEvent.Context;

public record InventoryActionPayload(int containerId, int slotIndex, boolean allMatching) implements CustomPacketPayload {
    public static final Type<InventoryActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(VanillaTweaks.MOD_ID, "inventory_action"));
    public static final StreamCodec<RegistryFriendlyByteBuf, InventoryActionPayload> STREAM_CODEC = CustomPacketPayload.codec(
            (payload, buf) -> { buf.writeVarInt(payload.containerId); buf.writeVarInt(payload.slotIndex); buf.writeBoolean(payload.allMatching); },
            buf -> new InventoryActionPayload(buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(InventoryActionPayload payload, Context context) {
        ServerPlayer player=context.getSender();
        if (player == null) return;
        AbstractContainerMenu menu = player.containerMenu;
        if (menu.containerId != payload.containerId || payload.slotIndex < 0 || payload.slotIndex >= menu.slots.size()) return;
        Slot source = menu.getSlot(payload.slotIndex);
        if (!source.hasItem() || !source.mayPickup(player)) return;
        if (payload.allMatching) {
            ItemStack match = source.getItem().copy();
            Object sourceContainer = source.container;
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot candidate = menu.getSlot(i);
                if (candidate.container == sourceContainer && candidate.hasItem()
                        && ItemStack.isSameItemSameComponents(candidate.getItem(), match)) menu.quickMoveStack(player, i);
            }
        } else {
            moveOne(menu, source);
        }
        menu.broadcastChanges();
    }

    private static void moveOne(AbstractContainerMenu menu, Slot source) {
        ItemStack sourceStack = source.getItem();
        for (Slot target : menu.slots) {
            if (target.container == source.container || !target.mayPlace(sourceStack)) continue;
            ItemStack targetStack = target.getItem();
            if (targetStack.isEmpty()) {
                target.set(sourceStack.copyWithCount(1));
                sourceStack.shrink(1);
                source.setChanged(); target.setChanged(); return;
            }
            if (ItemStack.isSameItemSameComponents(sourceStack, targetStack)
                    && targetStack.getCount() < target.getMaxStackSize(sourceStack)) {
                targetStack.grow(1);
                sourceStack.shrink(1);
                source.setChanged(); target.setChanged(); return;
            }
        }
    }
}
