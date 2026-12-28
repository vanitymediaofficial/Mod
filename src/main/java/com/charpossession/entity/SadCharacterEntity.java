package com.charpossession.entity;

import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.world.World;

public class SadCharacterEntity extends CharacterEntity {
    public SadCharacterEntity(EntityType<? extends PathAwareEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public CharacterVariant getVariant() {
        return CharacterVariant.SAD;
    }
}
