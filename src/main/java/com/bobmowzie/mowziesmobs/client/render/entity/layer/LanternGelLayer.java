package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelLantern;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieMobRenderer;
import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieLivingRenderState;
import com.bobmowzie.mowziesmobs.server.entity.lantern.EntityLantern;
import com.ilexiconn.llibrary.client.model.tools.BasicModelBase;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;

public class LanternGelLayer<T extends EntityLantern> extends RenderLayer<MowzieLivingRenderState<T>, ModelLantern<T>> {
    private final ModelLantern<T> model = new ModelLantern<>(true);
    private final MowzieMobRenderer<T, ModelLantern<T>> renderer;

    public LanternGelLayer(MowzieMobRenderer<T, ModelLantern<T>> renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, MowzieLivingRenderState<T> state, float yRot, float xRot) {
        if (!state.entity.isInvisible()) {
            BasicModelBase.submitPosed(model, state, matrixStackIn, collector, RenderTypes.entityTranslucent(renderer.getTextureLocation(state.entity)), packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        }
    }
}
