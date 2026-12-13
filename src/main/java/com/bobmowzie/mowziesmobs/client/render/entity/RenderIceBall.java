package com.bobmowzie.mowziesmobs.client.render.entity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelIceBall;
import com.bobmowzie.mowziesmobs.server.entity.effects.EntityIceBall;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class RenderIceBall extends MowzieEntityRenderer<EntityIceBall> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/ice_ball.png");
    public ModelIceBall model;

    public RenderIceBall(EntityRendererProvider.Context mgr) {
        super(mgr);
        model = new ModelIceBall();
    }

    public Identifier getTextureLocation(EntityIceBall entity) {
        return TEXTURE;
    }

    @Override
    public void render(EntityIceBall entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn) {
        matrixStackIn.pushPose();
        matrixStackIn.rotate(Axis.YN.rotation(entityYaw * (float) Math.PI / 180f));
        matrixStackIn.translate(0, -0.5f, 0);
        MowzieRenderUtils.submitGeometry(collector, matrixStackIn, RenderTypes.entityTranslucent(TEXTURE), (drawStack, ivertexbuilder) -> {
            model.setupAnim(entityIn, 0, 0, entityIn.tickCount + partialTicks, 0, 0);
            model.renderModel(drawStack, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        });
        matrixStackIn.popPose();
    }
}
