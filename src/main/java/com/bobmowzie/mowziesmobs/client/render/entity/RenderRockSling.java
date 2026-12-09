package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelRockSling;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityRockSling;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class RenderRockSling extends GeoEntityRenderer<EntityRockSling, EntityRenderState> {

    public RenderRockSling(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ModelRockSling());
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<EntityRenderState> renderPassInfo) {
        super.adjustRenderPose(renderPassInfo);
        float risingAnim = 2 * (float) (Math.pow(0.6 * (renderPassInfo.renderState().ageInTicks + 1), -3));
        renderPassInfo.poseStack().translate(0, 0.25 - risingAnim, 0);
    }

    @Override
    public RenderType getRenderType(EntityRenderState renderState, Identifier texture) {
        return RenderTypes.entityCutoutCull(texture);
    }
}
