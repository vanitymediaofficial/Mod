package com.charpossession.config;

import com.charpossession.animation.AnimationRegistry;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Persistent JSON configuration for custom animation keybinds.
 * Saved to <minecraft>/config/charpossession.json
 */
public class ModConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("charpossession.json");

    private static ModConfig instance;

    public Map<String, Integer> animationKeybinds = new LinkedHashMap<>();

    public ModConfig() {
        resetDefaults();
    }

    public void resetDefaults() {
        animationKeybinds.clear();
        for (AnimationRegistry.CustomAnimationEntry entry : AnimationRegistry.getCustomAnimations()) {
            animationKeybinds.put(entry.id(), entry.defaultGlfwKey());
        }
    }

    public int getKeyForAnimation(String animationId) {
        AnimationRegistry.CustomAnimationEntry entry = AnimationRegistry.getCustom(animationId);
        int fallback = entry != null ? entry.defaultGlfwKey() : -1;
        return animationKeybinds.getOrDefault(animationId, fallback);
    }

    public void setKeyForAnimation(String animationId, int glfwKey) {
        if (AnimationRegistry.isValidCustom(animationId)) {
            animationKeybinds.put(animationId, glfwKey);
        }
    }

    public static ModConfig getInstance() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    public static ModConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
                if (loaded != null) {
                    // Ensure any newly registered animations exist
                    for (AnimationRegistry.CustomAnimationEntry entry : AnimationRegistry.getCustomAnimations()) {
                        loaded.animationKeybinds.putIfAbsent(entry.id(), entry.defaultGlfwKey());
                    }
                    return loaded;
                }
            } catch (IOException ignored) {
            }
        }
        ModConfig cfg = new ModConfig();
        cfg.save();
        return cfg;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }
}
