package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.entity.MowzieGeckoEntity;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;

/** Draws an item at a bone's pivot, as GeckoLib 4's {@code BlockAndItemGeoLayer} did. */
public class GeckoItemlayer<T extends MowzieGeckoEntity> extends MowzieGeoLayer<T> {
    private final String boneName;
    protected ItemStack renderedItem;

    public GeckoItemlayer(GeoRenderer<T, Void, LivingEntityRenderState> rendererIn, String boneName, ItemStack renderedItem) {
        super(rendererIn);
        this.boneName = boneName;
        this.renderedItem = renderedItem;
    }

    protected ItemStack getStack(T animatable) {
        return renderedItem;
    }

    protected ItemDisplayContext getTransformTypeForStack(MowzieGeoBone bone, ItemStack stack, T animatable) {
        return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
    }

    @Override
    protected void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, T animatable, float partialTick) {
        MowzieGeoBone bone = ((MowzieGeoModel<T>) getGeoModel()).getMowzieBone(boneName);
        if (bone == null || bone.isHidden()) return;
        ItemStack stack = getStack(animatable);
        if (stack == null || stack.isEmpty()) return;

        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(bone.getPose());
        poseStack.last().normal().set(new Matrix3f(bone.getPose()).normal());
        renderStackForBone(poseStack, bone, stack, animatable, renderTasks, renderPassInfo.packedLight(), renderPassInfo.packedOverlay());
    }

    protected void renderStackForBone(PoseStack poseStack, MowzieGeoBone bone, ItemStack stack, T animatable, SubmitNodeCollector renderTasks, int packedLight, int packedOverlay) {
        ItemStackRenderState itemRenderState = new ItemStackRenderState();
        Minecraft.getInstance().getItemModelResolver().updateForLiving(itemRenderState, stack, getTransformTypeForStack(bone, stack, animatable), animatable);
        itemRenderState.submit(poseStack, renderTasks, packedLight, packedOverlay, 0);
    }
}
