package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelWroughtnaut;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieMobRenderer;
import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieLivingRenderState;
import com.bobmowzie.mowziesmobs.server.entity.wroughtnaut.EntityWroughtnaut;
import com.ilexiconn.llibrary.client.model.tools.BasicModelBase;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;

public class WroughtnautEyesLayer<T extends EntityWroughtnaut> extends RenderLayer<MowzieLivingRenderState<T>, ModelWroughtnaut<T>> {
    private final ModelWroughtnaut<T> model = new ModelWroughtnaut<>(true);
    private final MowzieMobRenderer<T, ModelWroughtnaut<T>> renderer;

    public WroughtnautEyesLayer(MowzieMobRenderer<T, ModelWroughtnaut<T>> renderer) {
        super(renderer);
        this.renderer = renderer;
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, MowzieLivingRenderState<T> state, float yRot, float xRot) {
        if (!state.entity.isInvisible()) {
            BasicModelBase.submitPosed(model, state, matrixStackIn, collector, RenderTypes.eyes(renderer.getTextureLocation(state.entity)), packedLightIn, LivingEntityRenderer.getOverlayCoords(state, 0.0F), -1);
        }
    }
}
