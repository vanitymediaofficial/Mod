package com.charpossession.client.input;

import com.charpossession.animation.AnimationRegistry;
import com.charpossession.config.ModConfig;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

/**
 * Registers the Z config GUI keybind and tracks per-animation configurable keybinds.
 */
public final class CharacterKeybinds {
    public static KeyBinding OPEN_GUI_KEY;
    private static final Map<String, Boolean> WAS_PRESSED = new HashMap<>();

    public static void register() {
        OPEN_GUI_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.charpossession.open_gui",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_Z,
                "category.charpossession.main"
        ));
    }

    /**
     * Returns true exactly once on the tick an animation's configured key is pressed.
     */
    public static boolean wasAnimationKeyJustPressed(MinecraftClient client, String animId) {
        if (client.currentScreen != null) return false;
        int glfwKey = ModConfig.getInstance().getKeyForAnimation(animId);
        if (glfwKey <= 0) return false;

        long handle = client.getWindow().getHandle();
        boolean pressed = InputUtil.isKeyPressed(handle, glfwKey);
        boolean previouslyPressed = WAS_PRESSED.getOrDefault(animId, false);
        WAS_PRESSED.put(animId, pressed);
        return pressed && !previouslyPressed;
    }

    public static void clearStates() {
        WAS_PRESSED.clear();
    }

    public static String getKeyName(int glfwKey) {
        if (glfwKey <= 0) return "None";
        return InputUtil.Type.KEYSYM.createFromCode(glfwKey).getLocalizedText().getString();
    }

    private CharacterKeybinds() {}
}
