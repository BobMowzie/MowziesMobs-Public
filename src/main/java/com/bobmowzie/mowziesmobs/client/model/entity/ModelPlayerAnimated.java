package com.bobmowzie.mowziesmobs.client.model.entity;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Player model posed only by the animated player's bones; sleeves, pants, jacket and hat are child parts in 26.x. */
public class ModelPlayerAnimated extends PlayerModel {
    public ModelPlayerAnimated(ModelPart root, boolean smallArmsIn) {
        super(root, smallArmsIn);
    }

    @Override
    public void setupAnim(AvatarRenderState state) {
        resetPose();
        ModelBipedAnimated.copyFromGeckoModel(this, state);
    }
}
