package com.charpossession.client.renderer;

import com.charpossession.entity.CharacterEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CharacterRenderer extends GeoEntityRenderer<CharacterEntity> {
    public CharacterRenderer(EntityRendererFactory.Context renderManager) {
        super(renderManager, new CharacterGeoModel());
        this.shadowRadius = 0.5f;
    }
}
