package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public abstract class LivingDamageEvent extends LivingEvent {
    private final DamageSource source;
    protected float newDamage;

    protected LivingDamageEvent(LivingEntity entity, DamageSource source, float newDamage) {
        super(entity);
        this.source = source;
        this.newDamage = newDamage;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getNewDamage() {
        return newDamage;
    }

    /** After armour and magic absorption, before health is reduced. */
    public static class Pre extends LivingDamageEvent {
        public Pre(LivingEntity entity, DamageSource source, float newDamage) {
            super(entity, source, newDamage);
        }

        public void setNewDamage(float newDamage) {
            this.newDamage = newDamage;
        }
    }

    public static class Post extends LivingDamageEvent {
        public Post(LivingEntity entity, DamageSource source, float newDamage) {
            super(entity, source, newDamage);
        }
    }
}
