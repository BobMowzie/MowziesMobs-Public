package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public abstract class MobEffectEvent extends LivingEvent {
    private final MobEffectInstance effectInstance;

    protected MobEffectEvent(LivingEntity entity, MobEffectInstance effectInstance) {
        super(entity);
        this.effectInstance = effectInstance;
    }

    public MobEffectInstance getEffectInstance() {
        return effectInstance;
    }

    public static class Applicable extends MobEffectEvent {
        public enum Result { APPLY, DEFAULT, DO_NOT_APPLY }

        private Result result = Result.DEFAULT;

        public Applicable(LivingEntity entity, MobEffectInstance effectInstance) {
            super(entity, effectInstance);
        }

        public Result getResult() {
            return result;
        }

        public void setResult(Result result) {
            this.result = result;
        }
    }

    /** Fires before the effect is stored, so the entity does not have it yet. */
    public static class Added extends MobEffectEvent {
        public Added(LivingEntity entity, MobEffectInstance effectInstance) {
            super(entity, effectInstance);
        }
    }

    /** Fires for every removal, including expiry. */
    public static class Remove extends MobEffectEvent {
        public Remove(LivingEntity entity, MobEffectInstance effectInstance) {
            super(entity, effectInstance);
        }
    }
}
