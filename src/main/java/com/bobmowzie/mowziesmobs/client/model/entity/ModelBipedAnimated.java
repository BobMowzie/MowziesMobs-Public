package com.bobmowzie.mowziesmobs.client.model.entity;

import com.bobmowzie.mowziesmobs.client.model.tools.ModelPartMatrix;
import com.bobmowzie.mowziesmobs.client.render.MMRenderStateData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import java.util.Map;

/** Humanoid model that follows the animated player's bones when the render state carries their poses. */
public class ModelBipedAnimated extends HumanoidModel<HumanoidRenderState> {
    public ModelBipedAnimated(ModelPart root) {
        super(root);
    }

    @Override
    public void setupAnim(HumanoidRenderState state) {
        super.setupAnim(state);
        copyFromGeckoModel(this, state);
    }

    /** Pins the main parts to the bone poses on the state, or releases them when it has none. Children follow. */
    public static void copyFromGeckoModel(HumanoidModel<?> bipedModel, HumanoidRenderState state) {
        Map<String, PoseStack.Pose> poses = state.getData(MMRenderStateData.GECKO_PLAYER_POSES);
        ModelPartMatrix.setWorldPose(bipedModel.head, poses == null ? null : poses.get("Head"));
        ModelPartMatrix.setWorldPose(bipedModel.body, poses == null ? null : poses.get("Body"));
        ModelPartMatrix.setWorldPose(bipedModel.rightArm, poses == null ? null : poses.get("RightArm"));
        ModelPartMatrix.setWorldPose(bipedModel.leftArm, poses == null ? null : poses.get("LeftArm"));
        ModelPartMatrix.setWorldPose(bipedModel.rightLeg, poses == null ? null : poses.get("RightLeg"));
        ModelPartMatrix.setWorldPose(bipedModel.leftLeg, poses == null ? null : poses.get("LeftLeg"));
    }
}
