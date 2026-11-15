package com.bobmowzie.mowziesmobs.client.model.tools.geckolib;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animation.AnimationController;
import com.geckolib.animation.RawAnimation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public class MowzieAnimationController<T extends GeoAnimatable> extends AnimationController<T> {
    private final double timingOffset;

    public MowzieAnimationController(String name, int transitionLength, AnimationController.AnimationStateHandler<T> animationHandler, double timingOffset) {
        super(name, transitionLength, animationHandler);
        this.timingOffset = timingOffset;
    }

    // GeckoLib advances the timeline by the animatable's age since it last rendered, so an animation started
    // off-screen would skip ahead. Anchoring the age here starts it at the moment the behaviour starts.
    public void playAnimation(T animatable, RawAnimation animation) {
        reset();
        setAnimation(animation);
        setTransitionTicks(0);
        timelineTime = timingOffset;
        if (animatable instanceof Entity entity) {
            lastAnimatableAge = entity.tickCount + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        }
    }

    public void transitionLength(int ticks) {
        setTransitionTicks(ticks);
    }
}
