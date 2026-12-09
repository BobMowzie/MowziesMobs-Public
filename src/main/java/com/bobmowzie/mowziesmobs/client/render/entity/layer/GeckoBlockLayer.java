package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.geckolib.renderer.layer.GeoRenderLayer;
import com.geckolib.util.RenderUtil;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiFunction;

/** Draws a block at each bone {@code blockForBone} picks, centred on the bone's pivot. Needs a {@link MowzieGeoModel}. */
public class GeckoBlockLayer<T extends GeoAnimatable, O, R extends GeoRenderState> extends GeoRenderLayer<T, O, R> {
    private final BiFunction<GeoBone, T, BlockState> blockForBone;
    private final float blockOffsetY;

    public GeckoBlockLayer(GeoRenderer<T, O, R> rendererIn, BiFunction<GeoBone, T, BlockState> blockForBone) {
        this(rendererIn, blockForBone, 0);
    }

    public GeckoBlockLayer(GeoRenderer<T, O, R> rendererIn, BiFunction<GeoBone, T, BlockState> blockForBone, float blockOffsetY) {
        super(rendererIn);
        this.blockForBone = blockForBone;
        this.blockOffsetY = blockOffsetY;
    }

    @Override
    public void submitRenderTask(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks) {
        T animatable = MowzieGeoModel.animatableOf(renderPassInfo.renderState());
        if (animatable == null || renderPassInfo.model().isMissingno()) return;
        renderPassInfo.renderPosed(() -> {
            for (GeoBone bone : renderPassInfo.model().topLevelBones()) {
                submitBone(renderPassInfo, renderTasks, animatable, bone);
            }
        });
    }

    private void submitBone(RenderPassInfo<R> renderPassInfo, SubmitNodeCollector renderTasks, T animatable, GeoBone bone) {
        PoseStack poseStack = renderPassInfo.poseStack();
        poseStack.pushPose();
        RenderUtil.prepMatrixForBone(poseStack, bone);
        BlockState blockState = blockForBone.apply(bone, animatable);
        if (blockState != null) {
            poseStack.pushPose();
            bone.translateToPivotPoint(poseStack);
            poseStack.translate(-0.5F, blockOffsetY, -0.5F);
            MowzieRenderUtils.submitBlock(blockState, poseStack, renderTasks, renderPassInfo.packedLight(), renderPassInfo.packedOverlay());
            poseStack.popPose();
        }
        for (GeoBone child : bone.children()) {
            submitBone(renderPassInfo, renderTasks, animatable, child);
        }
        poseStack.popPose();
    }
}
