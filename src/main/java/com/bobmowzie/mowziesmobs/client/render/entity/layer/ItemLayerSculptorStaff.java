package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.server.entity.sculptor.EntitySculptor;
import com.geckolib.renderer.base.GeoRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.item.ItemStack;

public class ItemLayerSculptorStaff extends GeckoItemlayer<EntitySculptor> {
    public ItemLayerSculptorStaff(GeoRenderer<EntitySculptor, Void, LivingEntityRenderState> rendererIn, String boneName) {
        super(rendererIn, boneName, null);
    }

    @Override
    protected ItemStack getStack(EntitySculptor animatable) {
        return animatable.heldStaff;
    }

    @Override
    protected void renderStackForBone(PoseStack poseStack, MowzieGeoBone bone, ItemStack stack, EntitySculptor animatable, SubmitNodeCollector renderTasks, int packedLight, int packedOverlay) {
        poseStack.pushPose();
        float disappearProgress = Math.min(animatable.disappearController * 2f, 1f);
        poseStack.scale(1.0f - disappearProgress, 1.0f - disappearProgress, 1.0f - disappearProgress);
        super.renderStackForBone(poseStack, bone, stack, animatable, renderTasks, packedLight, packedOverlay);
        poseStack.popPose();
    }
}
