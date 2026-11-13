package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelDynamicsTester;
import com.bobmowzie.mowziesmobs.server.entity.EntityDynamicsTester;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.Identifier;

/**
 * Created by BobMowzie on 8/30/2018.
 */
public class RenderDynamicsTester extends MobRenderer<EntityDynamicsTester, ModelDynamicsTester<EntityDynamicsTester>> {
    private static final Identifier TEXTURE_STONE = Identifier.withDefaultNamespace("textures/blocks/stone.png");

    public RenderDynamicsTester(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelDynamicsTester<>(), 0.5f);
    }

    @Override
    protected float getFlipDegrees(EntityDynamicsTester entity) {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EntityDynamicsTester entity) {
        return TEXTURE_STONE;
    }
}
