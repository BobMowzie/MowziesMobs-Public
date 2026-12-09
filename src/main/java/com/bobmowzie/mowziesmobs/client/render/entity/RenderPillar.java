package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelPillar;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.GeckoBlockLayer;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityGeomancyBase;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityPillar;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;

public class RenderPillar extends RenderGeomancyBase<EntityPillar> {
    private static final Identifier TEXTURE_DIRT = Identifier.withDefaultNamespace("textures/block/dirt.png");

    public RenderPillar(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelPillar());
        this.withRenderLayer(new GeckoBlockLayer<>(this,
                (bone, pillar) -> bone.parent() != null && bone.parent().name().equals(tierBoneName(pillar.getTier())) ? pillar.getBlock() : null,
                0.5f));
    }

    private static String tierBoneName(EntityGeomancyBase.GeomancyTier tier) {
        if (tier == EntityGeomancyBase.GeomancyTier.NONE) return "tier1";
        else if (tier == EntityGeomancyBase.GeomancyTier.SMALL) return "tier2";
        else if (tier == EntityGeomancyBase.GeomancyTier.MEDIUM) return "tier3";
        else if (tier == EntityGeomancyBase.GeomancyTier.LARGE) return "tier4";
        else return "tier5";
    }

    @Override
    public Identifier getTextureLocation(EntityRenderState renderState) {
        return TEXTURE_DIRT;
    }

    @Override
    public void submit(EntityRenderState renderState, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState cameraState) {
        EntityPillar pillar = MowzieGeoModel.animatableOf(renderState);
        if (pillar == null) return;
        float partialTick = renderState.getPartialTick();
        float height = pillar.prevPrevHeight + (pillar.prevHeight - pillar.prevPrevHeight) * partialTick;
        poseStack.pushPose();
        poseStack.translate(0, height - 0.5f, 0);

        int numRenders = (int) Math.ceil(pillar.getHeight()) + 1;
        for (int i = 0; i < numRenders; i++) {
            poseStack.translate(0, -1, 0);
            super.submit(renderState, poseStack, collector, cameraState);
        }
        poseStack.popPose();
    }
}
