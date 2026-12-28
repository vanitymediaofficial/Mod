package com.charpossession.entity;

import net.minecraft.util.Identifier;

public enum CharacterVariant {
    HAPPY("happy", "Happy Version",
            "geo/happy.geo.json",
            "textures/entity/happy.png"),
    SAD("sad", "Sad Version",
            "geo/sad.geo.json",
            "textures/entity/sad.png"),
    BLACK_FACE("blackface", "Black Face Version",
            "geo/black_face.geo.json",
            "textures/entity/black_face.png");

    private final String id;
    private final String displayName;
    private final Identifier modelId;
    private final Identifier textureId;

    CharacterVariant(String id, String displayName, String modelPath, String texturePath) {
        this.id = id;
        this.displayName = displayName;
        this.modelId = Identifier.of("charpossession", modelPath);
        this.textureId = Identifier.of("charpossession", texturePath);
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Identifier getModelId() {
        return modelId;
    }

    public Identifier getTextureId() {
        return textureId;
    }

    public static CharacterVariant fromId(String id) {
        for (CharacterVariant variant : values()) {
            if (variant.id.equalsIgnoreCase(id)) {
                return variant;
            }
        }
        return null;
    }
}
