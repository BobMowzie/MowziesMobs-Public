package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelBluff;
import com.bobmowzie.mowziesmobs.server.entity.bluff.EntityBluff;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class RenderBluff extends MowzieGeoEntityRenderer<EntityBluff> {
    public RenderBluff(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelBluff());
        shadowRadius = 0.5F;
    }
}
