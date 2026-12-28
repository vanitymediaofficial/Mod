package com.charpossession.inventory;

import com.charpossession.CharacterPossessionMod;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;

/**
 * Server-validated ScreenHandler for a possessed CharacterEntity's 41-slot inventory
 * (9 hotbar + 27 main + 4 armor + 1 offhand).
 */
public class CharacterInventoryScreenHandler extends ScreenHandler {
    private final Inventory characterInventory;

    public CharacterInventoryScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, new CharacterInventory());
    }

    public CharacterInventoryScreenHandler(int syncId, PlayerInventory playerInventory, Inventory characterInventory) {
        super(CharacterPossessionMod.CHARACTER_INVENTORY_HANDLER, syncId);
        this.characterInventory = characterInventory;
        checkSize(characterInventory, CharacterInventory.TOTAL_SIZE);
        characterInventory.onOpen(playerInventory.player);

        // Armor slots (36..39) on top row
        for (int i = 0; i < 4; i++) {
            this.addSlot(new Slot(characterInventory, CharacterInventory.ARMOR_START + i, 8 + i * 18, 18));
        }
        // Offhand slot (40)
        this.addSlot(new Slot(characterInventory, CharacterInventory.OFFHAND_SLOT, 98, 18));

        // Main inventory (9..35)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(characterInventory, 9 + col + row * 9, 8 + col * 18, 48 + row * 18));
            }
        }

        // Hotbar (0..8)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(characterInventory, col, 8 + col * 18, 106));
        }
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slotIndex) {
        ItemStack copy = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if (slot.hasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();
            if (slotIndex < 5) {
                if (!this.insertItem(stack, 5, CharacterInventory.TOTAL_SIZE, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.insertItem(stack, 0, 5, false)) {
                    return ItemStack.EMPTY;
                }
            }
            if (stack.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }
        }
        return copy;
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return this.characterInventory.canPlayerUse(player);
    }

    @Override
    public void onClosed(PlayerEntity player) {
        super.onClosed(player);
        this.characterInventory.onClose(player);
    }
}
