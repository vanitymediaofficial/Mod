package com.charpossession.client.gui;

import com.charpossession.inventory.CharacterInventoryScreenHandler;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public class CharacterInventoryScreen extends HandledScreen<CharacterInventoryScreenHandler> {
    public CharacterInventoryScreen(CharacterInventoryScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 176;
        this.backgroundHeight = 132;
        this.playerInventoryTitleY = 1000; // Hide vanilla player inventory label
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int x = this.x;
        int y = this.y;
        context.fill(x, y, x + this.backgroundWidth, y + this.backgroundHeight, 0xFFC6C6C6);
        context.drawBorder(x, y, this.backgroundWidth, this.backgroundHeight, 0xFF373737);

        // Label armor + offhand row
        context.drawText(this.textRenderer, "Armor", x + 8, y + 7, 0x404040, false);
        context.drawText(this.textRenderer, "Offhand", x + 98, y + 7, 0x404040, false);

        // Draw slot backgrounds
        for (int i = 0; i < 4; i++) drawSlotBox(context, x + 7 + i * 18, y + 17);
        drawSlotBox(context, x + 97, y + 17);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlotBox(context, x + 7 + col * 18, y + 47 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlotBox(context, x + 7 + col * 18, y + 105);
        }
    }

    private void drawSlotBox(DrawContext context, int sx, int sy) {
        context.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
        context.drawBorder(sx, sy, 18, 18, 0xFF373737);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }
}
