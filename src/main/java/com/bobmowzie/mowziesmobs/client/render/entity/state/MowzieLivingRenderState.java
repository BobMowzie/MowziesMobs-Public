package com.bobmowzie.mowziesmobs.client.render.entity.state;

import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;

/**
 * Carries the live entity, like the GeckoLib bridge's {@code MowzieDataTickets.ENTITY}: upstream models and layers read
 * entity fields directly. shortcut: fine while extract and submit run on the render thread in the same frame.
 */
public class MowzieLivingRenderState<T extends LivingEntity> extends LivingEntityRenderState {
    public T entity;
    public float partialTick;
    /** Poses the renderer's model for this entity; run before submitting layers and again when the model is drawn. */
    public Runnable modelPoser = () -> {};
}
