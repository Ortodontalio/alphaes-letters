package com.ortodontalio.alphaesletters.inventory;

import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

/**
 * Lightweight {@link WorldlyContainer} implementation backed by a {@link NonNullList}.
 *
 * <p>All methods provide sensible defaults for a generic inventory.
 * Serialization to/from NBT is done externally via
 * {@link ContainerHelper#saveAllItems} and {@link ContainerHelper#loadAllItems}
 * applied to {@link #getItems()}.
 */
@FunctionalInterface
public interface ImplementedInventory extends WorldlyContainer {

    /**
     * Returns the backing item list. The same instance must be returned on every call.
     */
    NonNullList<ItemStack> getItems();

    // ── Factories ────────────────────────────────────────────────────

    /**
     * Wraps an existing item list.
     */
    static ImplementedInventory of(NonNullList<ItemStack> items) {
        return () -> items;
    }

    /** Creates an empty inventory with the given number of slots. */
    static ImplementedInventory ofSize(int size) {
        return of(NonNullList.withSize(size, ItemStack.EMPTY));
    }

    // ── WorldlyContainer ─────────────────────────────────────────────

    @Override
    default int @NonNull [] getSlotsForFace(@NonNull Direction side) {
        int[] slots = new int[getItems().size()];
        for (int i = 0; i < slots.length; i++) {
            slots[i] = i;
        }
        return slots;
    }

    @Override
    default boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack stack, Direction side) {
        return true;
    }

    @Override
    default boolean canTakeItemThroughFace(int slot, @NonNull ItemStack stack, @NonNull Direction side) {
        return true;
    }

    // ── Container ────────────────────────────────────────────────────

    @Override
    default int getContainerSize() {
        return getItems().size();
    }

    @Override
    default boolean isEmpty() {
        for (ItemStack stack : getItems()) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    default @NonNull ItemStack getItem(int slot) {
        return getItems().get(slot);
    }

    @Override
    default @NonNull ItemStack removeItem(int slot, int count) {
        ItemStack removed = ContainerHelper.removeItem(getItems(), slot, count);
        if (!removed.isEmpty()) {
            setChanged();
        }
        return removed;
    }

    @Override
    default @NonNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = getItems().get(slot);
        if (!stack.isEmpty()) {
            getItems().set(slot, ItemStack.EMPTY);
        }
        return stack;
    }

    @Override
    default void setItem(int slot, @NonNull ItemStack stack) {
        getItems().set(slot, stack);
        if (stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
    }

    @Override
    default void clearContent() {
        getItems().clear();
    }

    @Override
    default void setChanged() {
        // no-op — override when change tracking is needed
    }

    @Override
    default boolean stillValid(@NonNull Player player) {
        return true;
    }
}
