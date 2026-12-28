package com.charpossession.registry;

import com.charpossession.CharacterPossessionMod;
import com.charpossession.entity.BlackFaceCharacterEntity;
import com.charpossession.entity.CharacterEntity;
import com.charpossession.entity.CharacterVariant;
import com.charpossession.entity.HappyCharacterEntity;
import com.charpossession.entity.SadCharacterEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public final class ModEntities {
    public static final EntityType<HappyCharacterEntity> HAPPY_CHARACTER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(CharacterPossessionMod.MOD_ID, "happy_character"),
            EntityType.Builder.create(HappyCharacterEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6f, 1.85f)
                    .maxTrackingRange(128)
                    .build("happy_character")
    );

    public static final EntityType<SadCharacterEntity> SAD_CHARACTER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(CharacterPossessionMod.MOD_ID, "sad_character"),
            EntityType.Builder.create(SadCharacterEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6f, 1.85f)
                    .maxTrackingRange(128)
                    .build("sad_character")
    );

    public static final EntityType<BlackFaceCharacterEntity> BLACK_FACE_CHARACTER = Registry.register(
            Registries.ENTITY_TYPE,
            Identifier.of(CharacterPossessionMod.MOD_ID, "black_face_character"),
            EntityType.Builder.create(BlackFaceCharacterEntity::new, SpawnGroup.MISC)
                    .dimensions(0.6f, 1.85f)
                    .maxTrackingRange(128)
                    .build("black_face_character")
    );

    public static EntityType<? extends CharacterEntity> getByVariant(CharacterVariant variant) {
        return switch (variant) {
            case HAPPY -> HAPPY_CHARACTER;
            case SAD -> SAD_CHARACTER;
            case BLACK_FACE -> BLACK_FACE_CHARACTER;
        };
    }

    public static void register() {
        FabricDefaultAttributeRegistry.register(HAPPY_CHARACTER, CharacterEntity.createCharacterAttributes());
        FabricDefaultAttributeRegistry.register(SAD_CHARACTER, CharacterEntity.createCharacterAttributes());
        FabricDefaultAttributeRegistry.register(BLACK_FACE_CHARACTER, CharacterEntity.createCharacterAttributes());
    }

    private ModEntities() {}
}
