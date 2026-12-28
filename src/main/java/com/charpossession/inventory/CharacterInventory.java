package com.charpossession.inventory;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventories;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.collection.DefaultedList;

/**
 * Independent player-like inventory attached to every CharacterEntity:
 * - 0..8   : Hotbar (9 slots)
 * - 9..35  : Main inventory (27 slots)
 * - 36..39 : Armor slots (feet, legs, chest, head)
 * - 40     : Offhand slot
 */
public class CharacterInventory implements Inventory {
    public static final int HOTBAR_SIZE = 9;
    public static final int MAIN_SIZE = 36;
    public static final int ARMOR_START = 36;
    public static final int ARMOR_SIZE = 4;
    public static final int OFFHAND_SLOT = 40;
    public static final int TOTAL_SIZE = 41;

    private final DefaultedList<ItemStack> items = DefaultedList.ofSize(TOTAL_SIZE, ItemStack.EMPTY);
    private int selectedHotbarSlot = 0;

    public int getSelectedSlot() {
        return selectedHotbarSlot;
    }

    public void setSelectedSlot(int slot) {
        this.selectedHotbarSlot = Math.max(0, Math.min(HOTBAR_SIZE - 1, slot));
    }

    public ItemStack getSelectedStack() {
        return items.get(selectedHotbarSlot);
    }

    public ItemStack getOffhandStack() {
        return items.get(OFFHAND_SLOT);
    }

    public ItemStack getArmorStack(EquipmentSlot slot) {
        return switch (slot) {
            case FEET -> items.get(ARMOR_START);
            case LEGS -> items.get(ARMOR_START + 1);
            case CHEST -> items.get(ARMOR_START + 2);
            case HEAD -> items.get(ARMOR_START + 3);
            default -> ItemStack.EMPTY;
        };
    }

    public boolean insertStack(ItemStack stack) {
        if (stack.isEmpty()) return false;
        // Merge into existing stacks first
        for (int i = 0; i < MAIN_SIZE && !stack.isEmpty(); i++) {
            ItemStack existing = items.get(i);
            if (ItemStack.areItemsAndComponentsEqual(existing, stack) && existing.getCount() < existing.getMaxCount()) {
                int space = existing.getMaxCount() - existing.getCount();
                int toMove = Math.min(space, stack.getCount());
                existing.increment(toMove);
                stack.decrement(toMove);
            }
        }
        // Place remainder in empty slot
        for (int i = 0; i < MAIN_SIZE && !stack.isEmpty(); i++) {
            if (items.get(i).isEmpty()) {
                items.set(i, stack.copy());
                stack.setCount(0);
                return true;
            }
        }
        return stack.isEmpty();
    }

    @Override
    public int size() {
        return TOTAL_SIZE;
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) return false;
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return (slot >= 0 && slot < TOTAL_SIZE) ? items.get(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return Inventories.splitStack(items, slot, amount);
    }

    @Override
    public ItemStack removeStack(int slot) {
        return Inventories.removeStack(items, slot);
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        if (slot >= 0 && slot < TOTAL_SIZE) {
            items.set(slot, stack);
        }
    }

    @Override
    public void markDirty() {
        // Saved with entity NBT on chunk/world save
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return true;
    }

    @Override
    public void clear() {
        items.clear();
    }

    public void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        NbtCompound invNbt = new NbtCompound();
        Inventories.writeNbt(invNbt, items, lookup);
        invNbt.putInt("SelectedSlot", selectedHotbarSlot);
        nbt.put("CharacterInventory", invNbt);
    }

    public void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup lookup) {
        items.clear();
        if (nbt.contains("CharacterInventory")) {
            NbtCompound invNbt = nbt.getCompound("CharacterInventory");
            Inventories.readNbt(invNbt, items, lookup);
            selectedHotbarSlot = Math.max(0, Math.min(HOTBAR_SIZE - 1, invNbt.getInt("SelectedSlot")));
        }
    }
}
