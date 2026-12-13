package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.entity.elokosa.EntityElokosa;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class ElokosaTransformGeoLayer extends MowzieGeoLayer<EntityElokosa> {
    private static final Identifier TEXTURE = MMCommon.resource("textures/entity/elokosa_transforming.png");

    public ElokosaTransformGeoLayer(GeoRenderer<EntityElokosa, Void, LivingEntityRenderState> entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    protected void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, EntityElokosa animatable, float partialTick) {
        reRender(renderPassInfo, renderTasks, RenderTypes.entityTranslucent(TEXTURE), renderPassInfo.packedLight(), renderPassInfo.packedOverlay(),
                ARGB.colorFromFloat(getOpacity((MowzieGeoModel<EntityElokosa>) renderer.getGeoModel()), 1, 1, 1f));
    }

    private float getOpacity(MowzieGeoModel<EntityElokosa> model) {
        float textureBlend = 0;
        if (model.isInitialized()) {
            textureBlend = -model.getControllerValue("transformTextureController");
        }
        return textureBlend;
    }
}
