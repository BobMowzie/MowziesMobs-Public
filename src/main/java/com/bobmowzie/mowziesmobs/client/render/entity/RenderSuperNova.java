package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelSuperNova;
import com.bobmowzie.mowziesmobs.client.render.MMRenderType;
import com.bobmowzie.mowziesmobs.server.entity.effects.EntitySuperNova;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public class RenderSuperNova extends MowzieEntityRenderer<EntitySuperNova> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova.png");
    public static final Identifier[] TEXTURES = new Identifier[] {
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_1.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_2.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_3.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_4.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_5.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_6.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_7.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_8.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_9.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_10.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_11.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_12.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_13.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_14.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_15.png"),
            Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/effects/super_nova_16.png")
    };
    public ModelSuperNova<EntitySuperNova> model;

    public RenderSuperNova(EntityRendererProvider.Context mgr) {
        super(mgr);
        model = new ModelSuperNova<>();
    }

    public Identifier getTextureLocation(EntitySuperNova entity) {
        int index = entity.tickCount % TEXTURES.length;
        return TEXTURES[index];
    }

    @Override
    public void render(EntitySuperNova entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn) {
        matrixStackIn.pushPose();
        MowzieRenderUtils.submitGeometry(collector, matrixStackIn, MMRenderType.getGlowingEffect(this.getTextureLocation(entityIn)), (drawStack, ivertexbuilder) -> {
            model.setupAnim(entityIn, 0, 0, entityIn.tickCount + partialTicks, 0, 0);
            model.renderModel(drawStack, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
        });
        matrixStackIn.popPose();
    }
}
