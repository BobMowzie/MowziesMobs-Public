package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelEarthSpike;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.GeckoBlockLayer;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityEarthSpike;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

public class RenderEarthSpike extends RenderGeomancyBase<EntityEarthSpike> {
    public RenderEarthSpike(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelEarthSpike());
        this.withRenderLayer(new GeckoBlockLayer<>(this,
                (bone, animatable) -> {
                    if (bone.name().contains("block")) {
                        return animatable.getBlock();
                    }
                    return null;
                }));
    }
}
