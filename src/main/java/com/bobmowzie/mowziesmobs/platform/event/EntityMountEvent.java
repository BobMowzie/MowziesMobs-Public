package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.world.entity.Entity;

/** Mounting only; dismounts are not reported. */
public class EntityMountEvent extends Event {
    private final Entity entityMounting;
    private final Entity entityBeingMounted;

    public EntityMountEvent(Entity entityMounting, Entity entityBeingMounted) {
        this.entityMounting = entityMounting;
        this.entityBeingMounted = entityBeingMounted;
    }

    public Entity getEntityMounting() {
        return entityMounting;
    }

    public Entity getEntityBeingMounted() {
        return entityBeingMounted;
    }

    public boolean isMounting() {
        return true;
    }
}
