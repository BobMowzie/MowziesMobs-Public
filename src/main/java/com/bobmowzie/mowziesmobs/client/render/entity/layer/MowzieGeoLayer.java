package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer;
import com.bobmowzie.mowziesmobs.server.entity.MowzieGeckoEntity;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;

/** GeckoLib 5 layer for Mowzie's entity renderers, handed the entity like GeckoLib 4 layers were. */
public abstract class MowzieGeoLayer<T extends MowzieGeckoEntity> extends GeoRenderLayer<T, Void, LivingEntityRenderState> {
    protected MowzieGeoLayer(GeoRenderer<T, Void, LivingEntityRenderState> renderer) {
        super(renderer);
    }

    @Override
    public final void submitRenderTask(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
        T animatable = MowzieGeoEntityRenderer.entityOf(renderPassInfo.renderState());
        if (animatable == null) return;
        submit(renderPassInfo, renderTasks, animatable, renderPassInfo.renderState().getPartialTick());
    }

    protected abstract void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, T animatable, float partialTick);

    /** Draws the model again, posed as in the main pass. */
    protected void reRender(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, RenderType renderType, int packedLight, int packedOverlay, int color) {
        MowzieGeoEntityRenderer.submitPosedModel(renderPassInfo, renderTasks, renderType, packedLight, packedOverlay, color);
    }
}
