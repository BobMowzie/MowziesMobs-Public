package com.bobmowzie.mowziesmobs.client.render.entity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelPoisonBall;
import com.bobmowzie.mowziesmobs.server.entity.effects.EntityPoisonBall;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class RenderPoisonBall extends MowzieEntityRenderer<EntityPoisonBall> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/poison_ball.png");
    public ModelPoisonBall model;

    public RenderPoisonBall(EntityRendererProvider.Context mgr) {
        super(mgr);
        model = new ModelPoisonBall();
    }

    public Identifier getTextureLocation(EntityPoisonBall entity) {
        return TEXTURE;
    }

    @Override
    public void render(EntityPoisonBall entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn) {
        matrixStackIn.pushPose();
        matrixStackIn.rotate(Axis.YN.rotationDegrees(entityYaw));
        MowzieRenderUtils.submitGeometry(collector, matrixStackIn, RenderTypes.entityTranslucent(this.getTextureLocation(entityIn)), (drawStack, ivertexbuilder) -> {
            model.setupAnim(entityIn, 0, 0, entityIn.tickCount + partialTicks, 0, 0);
            model.renderModel(drawStack, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        });
        matrixStackIn.popPose();
    }
}
