package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer;
import com.bobmowzie.mowziesmobs.server.entity.MowzieGeckoEntity;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.util.RenderUtil;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

/** GeckoLib's auto-glowing layer, drawn over Mowzie's own bone poses. */
public class MowzieGlowingGeoLayer<T extends MowzieGeckoEntity> extends GeoRenderLayer<T, Void, LivingEntityRenderState> {
    public MowzieGlowingGeoLayer(GeoRenderer<T, Void, LivingEntityRenderState> renderer) {
        super(renderer);
    }

    @Override
    public void submitRenderTask(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks) {
        if (!renderPassInfo.willRender()) return;
        var texture = RenderUtil.getEmissiveResource(getTextureResource(renderPassInfo.renderState()));
        MowzieGeoEntityRenderer.submitPosedModel(renderPassInfo, renderTasks, RenderTypes.eyes(texture), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, renderPassInfo.renderColor());
    }
}
