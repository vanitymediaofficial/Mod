package com.charpossession.animation;

import com.charpossession.entity.CharacterEntity;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;

/**
 * Manages GeckoLib animation state transitions for all three character entities.
 * Custom cinematic animations take full priority over default movement animations.
 */
public final class CharacterAnimationManager {
    private static final RawAnimation ANIM_IDLE = RawAnimation.begin().thenLoop(AnimationRegistry.IDLE);
    private static final RawAnimation ANIM_WALK = RawAnimation.begin().thenLoop(AnimationRegistry.WALK);
    private static final RawAnimation ANIM_RUN = RawAnimation.begin().thenLoop(AnimationRegistry.RUN);
    private static final RawAnimation ANIM_JUMP = RawAnimation.begin().thenPlayAndHold(AnimationRegistry.JUMP);
    private static final RawAnimation ANIM_FALL = RawAnimation.begin().thenLoop(AnimationRegistry.FALL);
    private static final RawAnimation ANIM_LAND = RawAnimation.begin().thenPlayAndHold(AnimationRegistry.LAND);
    private static final RawAnimation ANIM_CROUCH = RawAnimation.begin().thenPlayAndHold(AnimationRegistry.CROUCHING);
    private static final RawAnimation ANIM_STAND = RawAnimation.begin().thenPlayAndHold(AnimationRegistry.STANDING);

    private static final RawAnimation ANIM_EMOTIONAL_SITTING = RawAnimation.begin().thenPlayAndHold(AnimationRegistry.EMOTIONAL_SITTING);
    private static final RawAnimation ANIM_DEFEATED_SITTING = RawAnimation.begin().thenPlayAndHold(AnimationRegistry.DEFEATED_SITTING);
    private static final RawAnimation ANIM_SITTING = RawAnimation.begin().thenPlayAndHold(AnimationRegistry.SITTING);

    public static void registerControllers(CharacterEntity entity, AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(entity, "movement", 4, CharacterAnimationManager::handleMovement));
        controllers.add(new AnimationController<>(entity, "cinematic", 2, CharacterAnimationManager::handleCinematic));
    }

    private static PlayState handleCinematic(AnimationState<CharacterEntity> state) {
        CharacterEntity entity = state.getAnimatable();
        String activeCustom = entity.getActiveCustomAnimation();
        if (activeCustom == null || activeCustom.isEmpty()) {
            state.getController().forceAnimationReset();
            return PlayState.STOP;
        }

        return switch (activeCustom) {
            case "emotional_sitting" -> state.setAndContinue(ANIM_EMOTIONAL_SITTING);
            case "defeated_sitting" -> state.setAndContinue(ANIM_DEFEATED_SITTING);
            case "sitting" -> state.setAndContinue(ANIM_SITTING);
            default -> PlayState.STOP;
        };
    }

    private static PlayState handleMovement(AnimationState<CharacterEntity> state) {
        CharacterEntity entity = state.getAnimatable();
        // Suppress movement animations while a cinematic animation is playing
        if (entity.isPlayingCustomAnimation()) {
            return PlayState.STOP;
        }

        if (entity.getLandingTicks() > 0) {
            return state.setAndContinue(ANIM_LAND);
        }

        if (!entity.isOnGround()) {
            if (entity.getVelocity().y > 0.08) {
                return state.setAndContinue(ANIM_JUMP);
            }
            return state.setAndContinue(ANIM_FALL);
        }

        if (entity.isCrouching()) {
            return state.setAndContinue(ANIM_CROUCH);
        }

        if (entity.getStandingTransitionTicks() > 0) {
            return state.setAndContinue(ANIM_STAND);
        }

        double horizontalSpeed = entity.getVelocity().horizontalLengthSquared();
        if (horizontalSpeed > 0.0025) {
            return entity.isSprinting()
                    ? state.setAndContinue(ANIM_RUN)
                    : state.setAndContinue(ANIM_WALK);
        }

        return state.setAndContinue(ANIM_IDLE);
    }

    private CharacterAnimationManager() {}
}
