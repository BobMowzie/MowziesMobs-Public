package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.render.MMRenderStateData;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.EquipmentAssetManager;

import java.util.Map;

public class GeckoCapeLayer extends CapeLayer {
    public GeckoCapeLayer(RenderLayerParent<AvatarRenderState, PlayerModel> playerModelIn, EntityModelSet modelSet, EquipmentAssetManager equipmentAssets) {
        super(playerModelIn, modelSet, equipmentAssets);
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
