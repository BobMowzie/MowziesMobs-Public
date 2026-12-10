package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.tools.dynamics.GeckoDynamicChain;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.EntityModelData;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieAnimationState;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieDataTickets;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.entity.MowzieGeckoEntity;
import com.geckolib.cache.model.GeoBone;
import com.geckolib.constant.DataTickets;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/**
 * Poses {@link MowzieGeoBone}s itself instead of using GeckoLib 5's bone pass, so upstream's custom bone
 * behaviour (inherit flags, rotation overrides, forced world matrices, dynamic chains) keeps working.
 * Bones are posed and their matrices tracked during submit; the cubes are drawn later from the captured poses.
 */
public abstract class MowzieGeoEntityRenderer<T extends MowzieGeckoEntity> extends GeoEntityRenderer<T, LivingEntityRenderState> {
    public record BonePose(GeoBone bone, PoseStack.Pose pose) {}

    /** The bone poses of one render pass, so layers can draw the same posed model again. */
    public record PosedBones(List<BonePose> poses) {}

    private static final DataTicket<PosedBones> POSED_BONES = DataTicket.create("mowziesmobs_posed_bones", PosedBones.class);

    protected Matrix4f entityRenderTranslations = new Matrix4f();
    protected Matrix4f modelRenderTranslations = new Matrix4f();

    protected MowzieGeoEntityRenderer(EntityRendererProvider.Context renderManager, GeoModel<T> modelProvider) {
        super(renderManager, modelProvider);
    }

    public MowzieGeoModel<T> getMowzieGeoModel() {
        return (MowzieGeoModel<T>) super.getGeoModel();
    }

    @SuppressWarnings("unchecked")
    public static <E> E entityOf(GeoRenderState renderState) {
        return (E) renderState.getGeckolibData(MowzieDataTickets.ENTITY);
    }

    public RenderType getRenderType(T animatable, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }

    @Override
    public RenderType getRenderType(LivingEntityRenderState renderState, Identifier texture) {
        return getRenderType(MowzieGeoEntityRenderer.<T>entityOf(renderState), texture);
    }

    @Override
    protected float getDeathMaxRotation(GeoRenderState renderState) {
        return 0;
    }

    @Override
    public void addRenderData(T animatable, Void relatedObject, LivingEntityRenderState renderState, float partialTick) {
        super.addRenderData(animatable, relatedObject, renderState, partialTick);
        renderState.addGeckolibData(MowzieDataTickets.ENTITY, animatable);
        float bodyYaw = Mth.rotLerp(partialTick, animatable.yBodyRotO, animatable.yBodyRot);
        float headYaw = Mth.rotLerp(partialTick, animatable.yHeadRotO, animatable.yHeadRot);
        float headPitch = Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot());
        renderState.addGeckolibData(MowzieDataTickets.ENTITY_MODEL_DATA, new EntityModelData(animatable.isPassenger(), animatable.isBaby(), Mth.wrapDegrees(headYaw - bodyYaw), headPitch));
        renderState.addGeckolibData(MowzieDataTickets.LIMB_SWING, animatable.walkAnimation.position(partialTick));
        renderState.addGeckolibData(MowzieDataTickets.LIMB_SWING_AMOUNT, animatable.walkAnimation.speed(partialTick));
    }

    /** Runs once per frame after the bones are posed, with their matrices up to date. */
    public void renderUpdates(T entity, float partialTick) {
    }

    @Override
    public void submitRenderTasks(RenderPassInfo<LivingEntityRenderState> renderPassInfo, OrderedSubmitNodeCollector renderTasks, RenderType renderType) {
        if (renderPassInfo.model().isMissingno()) {
            super.submitRenderTasks(renderPassInfo, renderTasks, renderType);
            return;
        }
        LivingEntityRenderState renderState = renderPassInfo.renderState();
        T animatable = entityOf(renderState);
        float partialTick = renderState.getPartialTick();
        entityRenderTranslations = new Matrix4f(renderPassInfo.getPreRenderMatrixState());
        modelRenderTranslations = new Matrix4f(renderPassInfo.getModelRenderMatrixState());

        List<BonePose> poses = new ArrayList<>();
        renderPassInfo.renderPosed(() -> poseBones(renderPassInfo, animatable, partialTick, poses));

        renderState.addGeckolibData(POSED_BONES, new PosedBones(poses));
        submitPosedModel(renderPassInfo, renderTasks, renderType, renderPassInfo.packedLight(), renderPassInfo.packedOverlay(), renderPassInfo.renderColor());

        float currentTime = animatable.tickCount + partialTick;
        if (currentTime != animatable.lastRenderUpdateTime) {
            renderUpdates(animatable, partialTick);
        }
        animatable.lastRenderUpdateTime = currentTime;
    }

    /** Draws the bones as posed by this pass's {@link #submitRenderTasks}, e.g. for overlay layers. */
    public static void submitPosedModel(RenderPassInfo<?> renderPassInfo, OrderedSubmitNodeCollector renderTasks, RenderType renderType, int packedLight, int packedOverlay, int renderColor) {
        PosedBones posedBones = renderPassInfo.renderState().getGeckolibData(POSED_BONES);
        if (posedBones == null) return;
        submitBonePoses(renderPassInfo, renderTasks, renderType, posedBones.poses(), packedLight, packedOverlay, renderColor);
    }

    /** Draws each bone's cubes at its recorded pose, at render time. */
    public static void submitBonePoses(RenderPassInfo<?> renderPassInfo, OrderedSubmitNodeCollector renderTasks, RenderType renderType, List<BonePose> poses, int packedLight, int packedOverlay, int renderColor) {
        renderTasks.submitCustomGeometry(renderPassInfo.poseStack(), renderType, (pose, vertexConsumer) -> {
            PoseStack poseStack = new PoseStack();
            for (BonePose bonePose : poses) {
                poseStack.last().set(bonePose.pose());
                bonePose.bone().render(renderPassInfo, poseStack, vertexConsumer, packedLight, packedOverlay, renderColor);
            }
        });
    }

    private void poseBones(RenderPassInfo<LivingEntityRenderState> renderPassInfo, T animatable, float partialTick, List<BonePose> poses) {
        MowzieGeoModel<T> model = getMowzieGeoModel();
        List<MowzieGeoBone> roots = model.prepareBones(renderPassInfo.model());
        long instanceId = renderPassInfo.renderState().getOrDefaultGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, 0L);
        model.setCustomAnimations(animatable, instanceId, new MowzieAnimationState<>(animatable, renderPassInfo.renderState()));

        if (animatable.dynamicChains != null) {
            for (GeckoDynamicChain chain : animatable.dynamicChains) {
                if (chain.chainOrig != null) {
                    for (MowzieGeoBone bone : chain.chainOrig) bone.setHidden(true);
                }
            }
        }

        PoseStack poseStack = renderPassInfo.poseStack();
        for (MowzieGeoBone root : roots) {
            poseBone(poseStack, animatable, root, partialTick, poses);
        }

        if (animatable.dynamicChains != null) {
            for (GeckoDynamicChain chain : animatable.dynamicChains) {
                chain.setChain();
                chain.updateChain(partialTick, this);
                if (chain.chainDynamic != null) {
                    for (MowzieGeoBone bone : chain.chainDynamic) {
                        if (bone != null) poseBone(poseStack, animatable, bone, partialTick, poses);
                    }
                }
                if (chain.chainOrig != null) {
                    for (MowzieGeoBone bone : chain.chainOrig) bone.setHidden(false);
                }
            }
        }
    }

    protected void poseBone(PoseStack poseStack, T animatable, MowzieGeoBone bone, float partialTick, List<BonePose> poses) {
        poseStack.pushPose();
        if (bone.isForceMatrixTransform()) {
            PoseStack.Pose last = poseStack.last();
            float lerpBodyRot = Mth.rotLerp(partialTick, animatable.yBodyRotO, animatable.yBodyRot);
            double d0 = Mth.lerp(partialTick, animatable.xOld, animatable.getX());
            double d1 = Mth.lerp(partialTick, animatable.yOld, animatable.getY());
            double d2 = Mth.lerp(partialTick, animatable.zOld, animatable.getZ());
            Matrix4f matrix4f = new Matrix4f();
            matrix4f = matrix4f.translate(0, -0.01f, 0);
            matrix4f = matrix4f.translate((float) -d0, (float) -d1, (float) -d2);
            matrix4f = matrix4f.mul(bone.getWorldSpaceMatrix());
            matrix4f = matrix4f.rotate(Axis.YP.rotationDegrees(-180f - lerpBodyRot));
            last.pose().mul(matrix4f);
            last.normal().mul(bone.getWorldSpaceNormal());

            translateAwayFromPivotPoint(poseStack, bone);
        }
        else {
            boolean rotOverride = bone.rotationOverride != null;

            poseStack.translate(-bone.getPosX() / 16f, bone.getPosY() / 16f, bone.getPosZ() / 16f);
            poseStack.translate(bone.getPivotX() / 16f, bone.getPivotY() / 16f, bone.getPivotZ() / 16f);

            if (!bone.inheritRotation && !bone.inheritTranslation) {
                poseStack.last().pose().identity();
                poseStack.last().pose().mul(this.entityRenderTranslations);
            } else if (!bone.inheritRotation) {
                Vector4f t = new Vector4f().mul(poseStack.last().pose());
                poseStack.last().pose().identity();
                poseStack.translate(t.x, t.y, t.z);
            } else if (!bone.inheritTranslation) {
                MowzieGeoBone.removeMatrixTranslation(poseStack.last().pose());
                poseStack.last().pose().mul(this.entityRenderTranslations);
            }

            if (rotOverride) {
                poseStack.last().pose().mul(bone.rotationOverride);
                poseStack.last().normal().mul(new Matrix3f(bone.rotationOverride));
            } else {
                if (bone.getRotZ() != 0) poseStack.rotate(Axis.ZP.rotation(bone.getRotZ()));
                if (bone.getRotY() != 0) poseStack.rotate(Axis.YP.rotation(bone.getRotY()));
                if (bone.getRotX() != 0) poseStack.rotate(Axis.XP.rotation(bone.getRotX()));
            }

            poseStack.scale(bone.getScaleX(), bone.getScaleY(), bone.getScaleZ());

            if (bone.isTrackingMatrices()) {
                Matrix4f poseState = new Matrix4f(poseStack.last().pose());
                Matrix4f localMatrix = invertAndMultiplyMatrices(poseState, this.entityRenderTranslations);

                bone.setPose(poseState);
                bone.setModelSpaceMatrix(invertAndMultiplyMatrices(poseState, this.modelRenderTranslations));
                bone.setLocalSpaceMatrix(translateMatrix(new Matrix4f(localMatrix), new Vector3f()));
                double d0 = Mth.lerp(partialTick, animatable.xOld, animatable.getX());
                double d1 = Mth.lerp(partialTick, animatable.yOld, animatable.getY());
                double d2 = Mth.lerp(partialTick, animatable.zOld, animatable.getZ());
                bone.setWorldSpaceMatrix(translateMatrix(new Matrix4f(localMatrix), new Vector3f((float) d0, (float) d1, (float) d2)));
            }

            translateAwayFromPivotPoint(poseStack, bone);
        }

        if (!bone.isHidden()) {
            poses.add(new BonePose(bone.getSource(), poseStack.last().copy()));
        }

        for (MowzieGeoBone childBone : bone.getChildBones()) {
            if (!bone.isHidingChildren() || childBone.isDynamicJoint()) {
                poseBone(poseStack, animatable, childBone, partialTick, poses);
            }
        }

        poseStack.popPose();
    }

    private static void translateAwayFromPivotPoint(PoseStack poseStack, MowzieGeoBone bone) {
        poseStack.translate(-bone.getPivotX() / 16f, -bone.getPivotY() / 16f, -bone.getPivotZ() / 16f);
    }

    private static Matrix4f invertAndMultiplyMatrices(Matrix4f baseMatrix, Matrix4f inputMatrix) {
        Matrix4f result = new Matrix4f(inputMatrix);
        result.invert();
        result.mul(baseMatrix);
        return result;
    }

    private static Matrix4f translateMatrix(Matrix4f matrix, Vector3f vector) {
        return matrix.m30(matrix.m30() + vector.x).m31(matrix.m31() + vector.y).m32(matrix.m32() + vector.z);
    }

    public Matrix4f getModelRenderMatrix() {
        return modelRenderTranslations;
    }
}
