package com.bobmowzie.mowziesmobs.client.render.entity.state;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;

/** Live entity for upstream's entity-typed render code; same shortcut as {@link MowzieLivingRenderState}. */
public class MowzieEntityRenderState<T extends Entity> extends EntityRenderState {
    public T entity;
    public float partialTick;
    public float entityYaw;
}
