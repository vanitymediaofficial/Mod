package com.charpossession.client.renderer;

import com.charpossession.CharacterPossessionMod;
import com.charpossession.animation.AnimationRegistry;
import com.charpossession.entity.CharacterEntity;
import net.minecraft.util.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class CharacterGeoModel extends GeoModel<CharacterEntity> {
    private static final Identifier SHARED_ANIMATIONS =
            Identifier.of(CharacterPossessionMod.MOD_ID, AnimationRegistry.ANIMATION_FILE);

    @Override
    public Identifier getModelResource(CharacterEntity animatable) {
        return animatable.getVariant().getModelId();
    }

    @Override
    public Identifier getTextureResource(CharacterEntity animatable) {
        return animatable.getVariant().getTextureId();
    }

    @Override
    public Identifier getAnimationResource(CharacterEntity animatable) {
        return SHARED_ANIMATIONS;
    }
}
