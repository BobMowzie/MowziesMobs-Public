package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieLivingRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelNaga;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.bobmowzie.mowziesmobs.server.entity.naga.EntityNaga;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RenderNaga extends MowzieMobRenderer<EntityNaga, ModelNaga<EntityNaga>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/naga.png");

    public RenderNaga(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelNaga<>(), 0);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EntityNaga entity) {
        return TEXTURE;
    }

    @Override
    public void submit(MowzieLivingRenderState<EntityNaga> state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, matrixStackIn, collector, camera);
        EntityNaga entityIn = state.entity;
        float entityYaw = Mth.rotLerp(state.partialTick, entityIn.yRotO, entityIn.getYRot());
        if (entityIn.getAnimation() == EntityNaga.SPIT_ANIMATION && entityIn.mouthPos != null && entityIn.mouthPos.length > 0) entityIn.mouthPos[0] = MowzieRenderUtils.getWorldPosFromModel(entityIn, entityYaw, getModel().mouthSocket);
    }
}