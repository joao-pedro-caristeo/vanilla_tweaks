package com.vanillatweaks.effects;

import com.vanillatweaks.compat.CuriosBundleTotemSupport;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraftforge.items.IItemHandlerModifiable;

import java.util.ArrayList;
import java.util.List;

/**
 * Locates a Totem of Undying stored inside a vanilla Bundle (in the player's inventory, or
 * equipped in a Curios slot) and detaches a single totem from it. This reuses the vanilla
 * {@link BundleContents} component and its public {@code Mutable} API exclusively; no parallel
 * storage is introduced.
 */
public final class InventoryTotemLocator {

    /** A single totem borrowed from a Bundle. {@link #rollback()} restores the Bundle if the totem ends up unused. */
    public static final class Loan {
        private final ItemStack totem;
        private final ItemStack bundleStack;
        private final BundleContents originalContents;

        private Loan(ItemStack totem, ItemStack bundleStack, BundleContents originalContents) {
            this.totem = totem;
            this.bundleStack = bundleStack;
            this.originalContents = originalContents;
        }

        public ItemStack totem() {
            return totem;
        }

        /** Undoes the removal: the Bundle keeps its original contents, including the totem. */
        public void rollback() {
            bundleStack.set(DataComponents.BUNDLE_CONTENTS, originalContents);
        }
    }

    public static Loan findInPlayerBundles(Player player) {
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            Loan loan = tryBorrow(stack);
            if (loan != null) return loan;
        }
        return null;
    }

    public static Loan findInCuriosBundles(Player player) {
        var equipped = CuriosBundleTotemSupport.getEquippedCurios(player);
        if (equipped.isEmpty()) return null;

        IItemHandlerModifiable handler = equipped.get();
        for (int i = 0; i < handler.getSlots(); i++) {
            Loan loan = tryBorrow(handler.getStackInSlot(i));
            if (loan != null) return loan;
        }
        return null;
    }

    /**
     * Removes exactly one Totem of Undying from {@code bundleStack}'s contents (mutating its
     * BUNDLE_CONTENTS component in place) and returns it as a detached, count-1 stack, or
     * {@code null} if this stack is not a Bundle containing a totem. The rest of the contents
     * are rebuilt through {@link BundleContents.Mutable#tryInsert}, so weight and stacking stay
     * consistent with normal Bundle behavior; relative order is preserved.
     */
    private static Loan tryBorrow(ItemStack bundleStack) {
        BundleContents contents = bundleStack.get(DataComponents.BUNDLE_CONTENTS);
        if (contents == null || contents.isEmpty()) return null;

        List<ItemStack> ordered = new ArrayList<>();
        contents.itemCopyStream().forEach(ordered::add);

        int totemIndex = -1;
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).is(Items.TOTEM_OF_UNDYING)) {
                totemIndex = i;
                break;
            }
        }
        if (totemIndex == -1) return null;

        ItemStack found = ordered.get(totemIndex);
        ItemStack lentTotem = found.copyWithCount(1);
        if (found.getCount() > 1) {
            ordered.set(totemIndex, found.copyWithCount(found.getCount() - 1));
        } else {
            ordered.remove(totemIndex);
        }

        BundleContents.Mutable mutable = new BundleContents.Mutable(BundleContents.EMPTY);
        for (int i = ordered.size() - 1; i >= 0; i--) {
            mutable.tryInsert(ordered.get(i));
        }

        bundleStack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
        return new Loan(lentTotem, bundleStack, contents);
    }

    private InventoryTotemLocator() {}
}
