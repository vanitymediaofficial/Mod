package com.charpossession.client.gui;

import com.charpossession.animation.AnimationRegistry;
import com.charpossession.client.input.CharacterKeybinds;
import com.charpossession.config.ModConfig;
import com.charpossession.entity.CharacterVariant;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Main mod configuration GUI opened via the Z key.
 * Displays all three character cards (Happy, Sad, Black Face) and configurable
 * keybinds for all custom animations (Emotional Sitting, Defeated Sitting, Sitting).
 */
public class CharacterGui extends Screen {
    private String listeningForAnimId = null;
    private final Map<String, ButtonWidget> keybindButtons = new LinkedHashMap<>();

    public CharacterGui() {
        super(Text.translatable("screen.charpossession.config.title"));
    }

    @Override
    protected void init() {
        super.init();
        keybindButtons.clear();
        ModConfig config = ModConfig.getInstance();

        int centerX = this.width / 2;
        int startY = 128;
        int row = 0;

        for (AnimationRegistry.CustomAnimationEntry entry : AnimationRegistry.getCustomAnimations()) {
            int y = startY + row * 28;
            String animId = entry.id();
            int key = config.getKeyForAnimation(animId);
            String label = CharacterKeybinds.getKeyName(key);

            ButtonWidget btn = ButtonWidget.builder(
                    Text.literal(label),
                    button -> {
                        this.listeningForAnimId = animId;
                        button.setMessage(Text.literal("> Press Key <"));
                    }
            ).dimensions(centerX + 40, y, 120, 20).build();

            this.addDrawableChild(btn);
            keybindButtons.put(animId, btn);
            row++;
        }

        int footerY = startY + row * 28 + 18;
        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Reset Defaults"),
                button -> {
                    config.resetDefaults();
                    refreshButtonLabels();
                }
        ).dimensions(centerX - 155, footerY, 100, 20).build());

        this.addDrawableChild(ButtonWidget.builder(
                Text.literal("Save & Close"),
                button -> {
                    config.save();
                    this.close();
                }
        ).dimensions(centerX + 55, footerY, 100, 20).build());
    }

    private void refreshButtonLabels() {
        ModConfig config = ModConfig.getInstance();
        for (Map.Entry<String, ButtonWidget> e : keybindButtons.entrySet()) {
            e.getValue().setMessage(Text.literal(CharacterKeybinds.getKeyName(config.getKeyForAnimation(e.getKey()))));
        }
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (listeningForAnimId != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                listeningForAnimId = null;
                refreshButtonLabels();
                return true;
            }
            ModConfig.getInstance().setKeyForAnimation(listeningForAnimId, keyCode);
            listeningForAnimId = null;
            refreshButtonLabels();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        super.render(context, mouseX, mouseY, delta);

        int centerX = this.width / 2;
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, centerX, 16, 0xFFFFFF);

        // Draw 3 character selection cards
        int cardW = 112;
        int cardH = 68;
        int gap = 10;
        int totalW = cardW * 3 + gap * 2;
        int startX = centerX - totalW / 2;
        int cardY = 38;

        CharacterVariant[] variants = CharacterVariant.values();
        for (int i = 0; i < variants.length; i++) {
            int cx = startX + i * (cardW + gap);
            context.fill(cx, cardY, cx + cardW, cardY + cardH, 0xAA1E1E24);
            context.drawBorder(cx, cardY, cardW, cardH, 0xFF5A5A70);
            context.drawCenteredTextWithShadow(this.textRenderer, variants[i].getDisplayName(), cx + cardW / 2, cardY + 12, 0xFFE680);
            context.drawCenteredTextWithShadow(this.textRenderer, "§7/spawnmodel " + variants[i].getId(), cx + cardW / 2, cardY + 30, 0xAAAAAA);
            context.drawCenteredTextWithShadow(this.textRenderer, "§a3 Custom Anims", cx + cardW / 2, cardY + 48, 0x55FF55);
        }

        // Section heading
        context.drawCenteredTextWithShadow(this.textRenderer, "Animation Keybinds (Active While Possessing)", centerX, 114, 0xDDDDDD);

        // Animation names
        int startY = 128;
        int row = 0;
        for (AnimationRegistry.CustomAnimationEntry entry : AnimationRegistry.getCustomAnimations()) {
            int y = startY + row * 28 + 6;
            context.drawTextWithShadow(this.textRenderer, entry.displayName() + " (" + entry.durationSeconds() + "s)", centerX - 155, y, 0xFFFFFF);
            row++;
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
