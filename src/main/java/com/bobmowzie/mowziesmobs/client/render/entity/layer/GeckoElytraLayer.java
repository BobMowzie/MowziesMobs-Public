package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.render.MMRenderStateData;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import java.util.Map;

public class GeckoElytraLayer extends WingsLayer<AvatarRenderState, PlayerModel> {
    public GeckoElytraLayer(RenderLayerParent<AvatarRenderState, PlayerModel> rendererIn, EntityModelSet modelSet, EquipmentLayerRenderer equipmentRenderer) {
        super(rendererIn, modelSet, equipmentRenderer);
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, AvatarRenderState state, float yRot, float xRot) {
        Map<String, PoseStack.Pose> poses = state.getData(MMRenderStateData.GECKO_PLAYER_POSES);
        if (poses == null || !poses.containsKey("Body")) return;
        MowzieRenderUtils.transformStackToModelPart(matrixStackIn, poses.get("Body"));
        super.submit(matrixStackIn, collector, packedLightIn, state, yRot, xRot);
        matrixStackIn.popPose();
    }
}
