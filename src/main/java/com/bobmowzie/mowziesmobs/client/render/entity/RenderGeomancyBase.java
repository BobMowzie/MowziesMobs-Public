package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityGeomancyBase;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;

/** Geomancy models are drawn as blocks by a {@link com.bobmowzie.mowziesmobs.client.render.entity.layer.GeckoBlockLayer}, not as cubes. */
public class RenderGeomancyBase<T extends EntityGeomancyBase> extends GeoEntityRenderer<T, EntityRenderState> {
    private static final Identifier TEXTURE_STONE = Identifier.withDefaultNamespace("textures/blocks/stone.png");

    protected RenderGeomancyBase(EntityRendererProvider.Context context, MowzieGeoModel<T> modelProvider) {
        super(context, modelProvider);
    }

    @Override
    public Identifier getTextureLocation(EntityRenderState renderState) {
        return TEXTURE_STONE;
    }

    @Override
    public void submitRenderTasks(RenderPassInfo<EntityRenderState> renderPassInfo, OrderedSubmitNodeCollector renderTasks, RenderType renderType) {
    }
}
