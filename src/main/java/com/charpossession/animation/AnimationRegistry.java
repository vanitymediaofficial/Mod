package com.charpossession.animation;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Registry of all 11 animations loaded from the provided Bedrock animation JSONs.
 * Split into default movement animations and triggerable custom cinematic animations.
 */
public final class AnimationRegistry {
    public static final String ANIMATION_FILE = "animations/character.animation.json";

    // Default movement animations (auto-transition based on physics/state)
    public static final String IDLE = "animation.officer.idle";
    public static final String WALK = "animation.officer.walk";
    public static final String RUN = "animation.officer.run";
    public static final String JUMP = "animation.officer.jump";
    public static final String FALL = "animation.officer.fall";
    public static final String LAND = "animation.officer.land";
    public static final String CROUCHING = "animation.officer.crouching";
    public static final String STANDING = "animation.officer.standing";

    // Triggerable custom cinematic animations (separate configurable keybinds)
    public static final String EMOTIONAL_SITTING = "animation.officer.emotional_sitting";
    public static final String DEFEATED_SITTING = "animation.officer.defeated_sitting";
    public static final String SITTING = "animation.officer.sitting";

    public record CustomAnimationEntry(String id, String animationName, String displayName, double durationSeconds, int defaultGlfwKey) {
        public int durationTicks() {
            return (int) Math.ceil(durationSeconds * 20.0);
        }
    }

    private static final Map<String, CustomAnimationEntry> CUSTOM_ANIMATIONS = new LinkedHashMap<>();

    static {
        // Default keys chosen to avoid vanilla Minecraft conflicts (G, H, J)
        register(new CustomAnimationEntry("emotional_sitting", EMOTIONAL_SITTING, "Emotional Sitting", 28.0, 71)); // GLFW_KEY_G
        register(new CustomAnimationEntry("defeated_sitting", DEFEATED_SITTING, "Defeated Sitting", 30.0, 72));   // GLFW_KEY_H
        register(new CustomAnimationEntry("sitting", SITTING, "Sitting", 2.2, 74));                               // GLFW_KEY_J
    }

    private static void register(CustomAnimationEntry entry) {
        CUSTOM_ANIMATIONS.put(entry.id(), entry);
    }

    public static Collection<CustomAnimationEntry> getCustomAnimations() {
        return CUSTOM_ANIMATIONS.values();
    }

    public static CustomAnimationEntry getCustom(String id) {
        return CUSTOM_ANIMATIONS.get(id);
    }

    public static boolean isValidCustom(String id) {
        return id != null && CUSTOM_ANIMATIONS.containsKey(id);
    }

    private AnimationRegistry() {}
}
