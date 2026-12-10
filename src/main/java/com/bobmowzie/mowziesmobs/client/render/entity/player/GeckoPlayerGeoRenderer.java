package com.bobmowzie.mowziesmobs.client.render.entity.player;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer.BonePose;
import com.geckolib.renderer.GeoObjectRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * GeckoLib 5 pass for a {@link GeckoPlayer}: GeckoLib runs the animations, then the owning player renderer poses
 * and submits the bones itself inside {@link Pass#submit}, as upstream's GeckoLib 4 renderers did.
 */
public class GeckoPlayerGeoRenderer extends GeoObjectRenderer<GeckoPlayer, Void, GeoRenderState> {
    public interface Pass {
        void submit(RenderPassInfo<GeoRenderState> renderPassInfo, OrderedSubmitNodeCollector renderTasks);
    }

    private final Pass pass;

    public GeckoPlayerGeoRenderer(MowzieGeoModel<GeckoPlayer> model, Pass pass) {
        super(model);
        this.pass = pass;
    }

    @Override
    public void adjustRenderPose(RenderPassInfo<GeoRenderState> renderPassInfo) {
    }

    @Override
    public void submitRenderTasks(RenderPassInfo<GeoRenderState> renderPassInfo, OrderedSubmitNodeCollector renderTasks, RenderType renderType) {
        if (renderPassInfo.model().isMissingno()) return;
        pass.submit(renderPassInfo, renderTasks);
    }

    /**
     * GeckoLib 4's bone transform, optionally mirrored. {@code recorder} sees each bone at its pivot, before
     * the cubes are offset; visible bones are added to {@code poses}.
     */
    public static void poseBone(PoseStack poseStack, MowzieGeoBone bone, boolean mirror, List<BonePose> poses, BiConsumer<MowzieGeoBone, PoseStack> recorder) {
        poseStack.pushPose();
        if (mirror) {
            MowzieRenderUtils.translateMirror(poseStack, bone);
            MowzieRenderUtils.moveToPivotMirror(poseStack, bone);
            MowzieRenderUtils.rotateMirror(poseStack, bone);
        } else {
            poseStack.translate(-bone.getPosX() / 16f, bone.getPosY() / 16f, bone.getPosZ() / 16f);
            poseStack.translate(bone.getPivotX() / 16f, bone.getPivotY() / 16f, bone.getPivotZ() / 16f);
            if (bone.getRotZ() != 0) poseStack.rotate(Axis.ZP.rotation(bone.getRotZ()));
            if (bone.getRotY() != 0) poseStack.rotate(Axis.YP.rotation(bone.getRotY()));
            if (bone.getRotX() != 0) poseStack.rotate(Axis.XP.rotation(bone.getRotX()));
        }
        poseStack.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());
        recorder.accept(bone, poseStack);
        if (mirror) {
            MowzieRenderUtils.translateAwayFromPivotPointMirror(poseStack, bone);
        } else {
            poseStack.translate(-bone.getPivotX() / 16f, -bone.getPivotY() / 16f, -bone.getPivotZ() / 16f);
        }

        if (!bone.isHidden()) poses.add(new BonePose(bone.getSource(), poseStack.last().copy()));
        if (!bone.isHidingChildren()) {
            for (MowzieGeoBone child : bone.getChildBones()) poseBone(poseStack, child, mirror, poses, recorder);
        }
        poseStack.popPose();
    }
}
