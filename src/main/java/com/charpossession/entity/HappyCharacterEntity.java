package com.charpossession.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.world.World;

public class HappyCharacterEntity extends CharacterEntity {
    public HappyCharacterEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public CharacterVariant getVariant() {
        return CharacterVariant.HAPPY;
    }
}
