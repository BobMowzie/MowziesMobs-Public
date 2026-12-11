package com.bobmowzie.mowziesmobs.client.render.entity.player;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelGeckoPlayerThirdPerson;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelPlayerAnimated;
import com.bobmowzie.mowziesmobs.client.model.tools.MathUtils;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieAnimationState;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.render.MMRenderStateData;
import com.bobmowzie.mowziesmobs.client.render.entity.FrozenRenderHandler;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer.BonePose;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.*;
import com.bobmowzie.mowziesmobs.server.entity.frostmaw.EntityFrozenController;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.*;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Draws a player through the animated GeckoLib player model while an ability animation plays. The vanilla avatar
 * renderer hands such players over at submit ({@code LivingEntityRendererMixin}); this renderer reuses vanilla's
 * extracted {@link AvatarRenderState} and its own copies of the player layers.
 */
public class GeckoRenderPlayer extends AvatarRenderer<AbstractClientPlayer> {
    private static final Set<String> TRACKED_BONES = Set.of("LeftHeldItem", "RightHeldItem", "Head", "Body", "BodyLayer", "LeftArm", "RightArm", "RightLeg", "LeftLeg", "ParticleEmitterRoot");
    private static final Set<String> MODEL_PART_BONES = Set.of("Head", "Body", "LeftArm", "RightArm", "LeftLeg", "RightLeg");

    private final ModelGeckoPlayerThirdPerson geoModel;
    private final GeckoPlayerGeoRenderer geoRenderer;

    public Vec3 betweenHandsPos;
    public Vec3 particleEmitterRoot;

    private AvatarRenderState renderState;
    private CameraRenderState cameraState;
    private RenderType renderType;
    private GeckoPlayer animatable;

    public GeckoRenderPlayer(EntityRendererProvider.Context context, boolean slim, ModelGeckoPlayerThirdPerson geoModel) {
        super(context, slim);
        this.model = new ModelPlayerAnimated(context.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER), slim);

        this.layers.clear();
        ArmorModelSet<ModelPlayerAnimated> armorModels = ArmorModelSet.bake(slim ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR, context.getModelSet(), part -> new ModelPlayerAnimated(part, slim));
        this.addLayer(new HumanoidArmorLayer<>(this, armorModels, context.getEquipmentRenderer()));
        this.addLayer(new GeckoPlayerItemInHandLayer(this));
        this.addLayer(new ArrowLayer<>(this, context));
        this.addLayer(new Deadmau5EarsLayer(this, context.getModelSet()));
        this.addLayer(new GeckoCapeLayer(this, context.getModelSet(), context.getEquipmentAssets()));
        this.addLayer(new CustomHeadLayer<>(this, context.getModelSet(), context.getPlayerSkinRenderCache()));
        this.addLayer(new GeckoElytraLayer(this, context.getModelSet(), context.getEquipmentRenderer()));
        this.addLayer(new GeckoParrotOnShoulderLayer(this, context.getModelSet()));
        this.addLayer(new SpinAttackEffectLayer(this, context.getModelSet()));
        this.addLayer(new BeeStingerLayer<>(this, context));
        this.addLayer(new FrozenRenderHandler.LayerFrozen<>(this));
        this.addLayer(new SolarFlareLayer(this));
        this.addLayer(new SunblockLayer<>(this));

        this.geoModel = geoModel;
        this.geoModel.setUseSmallArms(slim);
        this.geoRenderer = new GeckoPlayerGeoRenderer(geoModel, this::submitPosed);
    }

    public ModelGeckoPlayerThirdPerson getGeckoModel() {
        return geoModel;
    }

    public ModelGeckoPlayerThirdPerson getAnimatedPlayerModel() {
        return geoModel;
    }

    public ItemModelResolver getItemModelResolver() {
        return itemModelResolver;
    }

    public void submitGecko(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, GeckoPlayer geckoPlayer) {
        AbstractClientPlayer player = (AbstractClientPlayer) geckoPlayer.getPlayer();
        boolean bodyVisible = isBodyVisible(state);
        boolean translucent = !bodyVisible && !state.isInvisibleToPlayer;
        RenderType type = getRenderType(state, bodyVisible, translucent, state.appearsGlowing());
        if (type == null) type = RenderTypes.entityCutout(getTextureLocation(state));

        renderState = state;
        cameraState = camera;
        renderType = type;
        animatable = geckoPlayer;
        geoModel.setTextureFromPlayer(player);
        setModelVisibilities(state);

        poseStack.pushPose();
        geoRenderer.performRenderPass(geckoPlayer, null, poseStack, collector, camera, state.lightCoords, Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
        poseStack.popPose();

        renderState = null;
        cameraState = null;
        animatable = null;

        if (state.nameTag != null) submitNameDisplay(state, poseStack, collector, camera);
    }

    private void setModelVisibilities(AvatarRenderState state) {
        ModelGeckoPlayerThirdPerson playermodel = getGeckoModel();
        if (!playermodel.isInitialized()) return;
        if (state.isSpectator) {
            playermodel.setVisible(false);
            playermodel.bipedHead().setHidden(false);
            playermodel.bipedHeadwear().setHidden(false);
        } else {
            playermodel.setVisible(true);
            playermodel.bipedHeadwear().setHidden(!state.showHat);
            playermodel.bipedBodywear().setHidden(!state.showJacket);
            playermodel.bipedLeftLegwear().setHidden(!state.showLeftPants);
            playermodel.bipedRightLegwear().setHidden(!state.showRightPants);
            playermodel.bipedLeftArmwear().setHidden(!state.showLeftSleeve);
            playermodel.bipedRightArmwear().setHidden(!state.showRightSleeve);
            playermodel.isSneak = state.isCrouching;
            geoModel.rightArmPose = state.rightArmPose;
            geoModel.leftArmPose = state.leftArmPose;
        }
    }

    /** Port of upstream's {@code actuallyRender}, run inside GeckoLib's pass once the keyframes are applied. */
    private void submitPosed(RenderPassInfo<GeoRenderState> renderPassInfo, OrderedSubmitNodeCollector renderTasks) {
        AvatarRenderState state = renderState;
        AbstractClientPlayer entity = (AbstractClientPlayer) animatable.getPlayer();
        float partialTick = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        PoseStack poseStack = renderPassInfo.poseStack();

        geoModel.isSitting = entity.isPassenger() && !(entity.getVehicle() instanceof EntityFrozenController);
        geoModel.isChild = state.isBaby;
        float bodyRot = state.bodyRot;
        float netHeadYaw = state.yRot;
        float headPitch = state.xRot;

        if (state.hasPose(Pose.SLEEPING)) {
            Direction direction = state.bedOrientation;
            if (direction != null) {
                float f4 = entity.getEyeHeight(Pose.STANDING) - 0.1F;
                poseStack.translate((float) (-direction.getStepX()) * f4, 0.0F, (float) (-direction.getStepZ()) * f4);
            }
        }

        float ageInTicks = state.ageInTicks;
        poseStack.scale(state.scale, state.scale, state.scale);
        this.scale(state, poseStack);
        float limbSwingAmount = 0.0F;
        float limbSwing = 0.0F;
        if (!geoModel.isSitting && entity.isAlive()) {
            limbSwingAmount = Math.min(state.walkAnimationSpeed, 1.0F);
            limbSwing = state.walkAnimationPos;
        }

        final float finalLimbSwing = limbSwing;
        final float finalLimbSwingAmount = limbSwingAmount;
        List<BonePose> poses = new ArrayList<>();
        renderPassInfo.renderPosed(() -> {
            List<MowzieGeoBone> roots = geoModel.prepareBones(renderPassInfo.model());
            long instanceId = renderPassInfo.renderState().getOrDefaultGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, 0L);
            geoModel.setCustomAnimations(animatable, instanceId, new MowzieAnimationState<>(animatable, renderPassInfo.renderState()));

            this.setupRotations(state, entity, poseStack, ageInTicks, bodyRot, partialTick, bodyRot + netHeadYaw);
            float bodyRotateAmount = this.geoModel.getControllerValueInverted("BodyRotateController");
            this.geoModel.setRotationAngles(entity, finalLimbSwing, finalLimbSwingAmount, ageInTicks, Mth.rotLerp(bodyRotateAmount, 0, netHeadYaw), headPitch, partialTick);
            poseStack.translate(0, 0.01f, 0);

            for (MowzieGeoBone root : roots) {
                GeckoPlayerGeoRenderer.poseBone(poseStack, root, false, poses, GeckoRenderPlayer::recordBone);
            }
        });

        if (geoModel.isInitialized()) computeWorldPositions(poseStack, bodyRot);

        Map<String, PoseStack.Pose> partPoses = new HashMap<>();
        for (String boneName : MODEL_PART_BONES) {
            MowzieGeoBone bone = geoModel.getMowzieBone(boneName);
            if (bone != null) partPoses.put(boneName, poseOf(bone));
        }
        state.setData(MMRenderStateData.GECKO_PLAYER_POSES, partPoses);

        if (!state.isInvisibleToPlayer) {
            int overlay = getOverlayCoords(state, getWhiteOverlayProgress(state));
            MowzieGeoEntityRenderer.submitBonePoses(renderPassInfo, renderTasks, renderType, poses, state.lightCoords, overlay, -1);
        }

        model.setupAnim(state);
        if (!state.isSpectator && renderTasks instanceof SubmitNodeCollector collector) {
            for (RenderLayer<AvatarRenderState, net.minecraft.client.model.player.PlayerModel> layer : this.layers) {
                layer.submit(poseStack, collector, state.lightCoords, state, netHeadYaw, headPitch);
            }
        }
    }

    // Upstream's extra transforms put the vanilla model parts on these bones.
    private static void recordBone(MowzieGeoBone bone, PoseStack poseStack) {
        String name = bone.getName();
        if (!TRACKED_BONES.contains(name)) return;
        poseStack.pushPose();
        if (!name.equals("LeftHeldItem") && !name.equals("RightHeldItem")) {
            poseStack.scale(-1.0F, -1.0F, 1.0F);
        }
        if (name.equals("Body")) poseStack.translate(0, -0.75, 0);
        if (name.equals("LeftArm")) poseStack.translate(-0.075, 0, 0);
        if (name.equals("RightArm")) poseStack.translate(0.075, 0, 0);
        PoseStack.Pose entry = poseStack.last();
        bone.setWorldSpaceNormal(new Matrix3f(entry.normal()));
        bone.setWorldSpaceMatrix(new Matrix4f(entry.pose()));
        poseStack.popPose();
    }

    private static PoseStack.Pose poseOf(MowzieGeoBone bone) {
        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(bone.getWorldSpaceMatrix());
        poseStack.last().normal().set(bone.getWorldSpaceNormal());
        return poseStack.last().copy();
    }

    private void computeWorldPositions(PoseStack poseStack, float bodyRot) {
        MowzieGeoBone leftHeldItem = geoModel.getMowzieBone("LeftHeldItem");
        MowzieGeoBone rightHeldItem = geoModel.getMowzieBone("RightHeldItem");

        Matrix4f worldMatInverted = new Matrix4f(poseStack.last().pose());
        worldMatInverted.invert();
        Matrix3f worldNormInverted = new Matrix3f(poseStack.last().normal());
        worldNormInverted.invert();
        PoseStack toWorldSpace = new PoseStack();
        toWorldSpace.rotate(MathUtils.quatFromRotationXYZ(0, -bodyRot + 180, 0, true));
        toWorldSpace.translate(0, -1.5f, 0);
        toWorldSpace.last().normal().mul(worldNormInverted);
        toWorldSpace.last().pose().mul(worldMatInverted);

        Vector4f leftHeldItemPos = new Vector4f(0, 0, 0, 1);
        leftHeldItemPos.mul(leftHeldItem.getWorldSpaceMatrix());
        leftHeldItemPos.mul(toWorldSpace.last().pose());
        Vec3 leftHeldItemPos3 = new Vec3(leftHeldItemPos.x(), leftHeldItemPos.y(), leftHeldItemPos.z());

        Vector4f rightHeldItemPos = new Vector4f(0, 0, 0, 1);
        rightHeldItemPos.mul(rightHeldItem.getWorldSpaceMatrix());
        rightHeldItemPos.mul(toWorldSpace.last().pose());
        Vec3 rightHeldItemPos3 = new Vec3(rightHeldItemPos.x(), rightHeldItemPos.y(), rightHeldItemPos.z());

        betweenHandsPos = rightHeldItemPos3.add(leftHeldItemPos3.subtract(rightHeldItemPos3).scale(0.5));

        MowzieGeoBone particleEmitterRootBone = geoModel.getMowzieBone("ParticleEmitterRoot");
        Vector4f emitterRootPos = new Vector4f(0, 0, 0, 1);
        emitterRootPos.mul(particleEmitterRootBone.getWorldSpaceMatrix());
        emitterRootPos.mul(toWorldSpace.last().pose());
        particleEmitterRoot = new Vec3(emitterRootPos.x(), emitterRootPos.y(), emitterRootPos.z());
    }

    protected void setupRotations(AvatarRenderState state, AbstractClientPlayer entityLiving, PoseStack matrixStackIn, float ageInTicks, float rotationYaw, float partialTicks, float headYaw) {
        float f = state.swimAmount;
        if (state.isFallFlying) {
            this.applyRotationsLivingRenderer(state, matrixStackIn, ageInTicks, rotationYaw, headYaw);
            float f2 = state.fallFlyingScale();
            if (!state.isAutoSpinAttack) {
                matrixStackIn.rotate(Axis.XP.rotationDegrees(f2 * (-90.0F - state.xRot)));
            }
            if (state.shouldApplyFlyingYRot) {
                matrixStackIn.rotate(Axis.YP.rotation(state.flyingYRot));
            }
        } else if (f > 0.0F) {
            float swimController = this.geoModel.getControllerValueInverted("SwimController");
            this.applyRotationsLivingRenderer(state, matrixStackIn, ageInTicks, rotationYaw, headYaw);
            float f3 = state.isInWater ? -90.0F - state.xRot : -90.0F;
            float f4 = Mth.lerp(f, 0.0F, f3) * swimController;
            matrixStackIn.rotate(Axis.XP.rotationDegrees(f4));
            if (state.isVisuallySwimming) {
                matrixStackIn.translate(0.0D, -1.0D, (double) 0.3F);
            }
        } else {
            this.applyRotationsLivingRenderer(state, matrixStackIn, ageInTicks, rotationYaw, headYaw);
        }
    }

    protected void applyRotationsLivingRenderer(AvatarRenderState state, PoseStack matrixStackIn, float ageInTicks, float rotationYaw, float headYaw) {
        if (this.isShaking(state)) {
            rotationYaw += (float) (Math.cos((double) ageInTicks * 3.25D) * Math.PI * (double) 0.4F);
        }

        Pose pose = state.pose;
        if (pose != Pose.SLEEPING) {
            float bodyRotateAmount = this.geoModel.getControllerValueInverted("BodyRotateController");
            matrixStackIn.rotate(Axis.YP.rotationDegrees(180.0F - Mth.rotLerp(bodyRotateAmount, headYaw, rotationYaw)));
        }

        if (state.deathTime > 0.0F) {
            float f = (state.deathTime - 1.0F) / 20.0F * 1.6F;
            f = Mth.sqrt(f);
            if (f > 1.0F) {
                f = 1.0F;
            }

            matrixStackIn.rotate(Axis.ZP.rotationDegrees(f * this.getFlipDegrees()));
        } else if (state.isAutoSpinAttack) {
            matrixStackIn.rotate(Axis.XP.rotationDegrees(-90.0F - state.xRot));
            matrixStackIn.rotate(Axis.YP.rotationDegrees(ageInTicks * -75.0F));
        } else if (pose == Pose.SLEEPING) {
            Direction direction = state.bedOrientation;
            float f1 = direction != null ? getFacingAngle(direction) : rotationYaw;
            matrixStackIn.rotate(Axis.YP.rotationDegrees(f1));
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(this.getFlipDegrees()));
            matrixStackIn.rotate(Axis.YP.rotationDegrees(270.0F));
        } else if (state.isUpsideDown) {
            matrixStackIn.translate(0.0F, state.boundingBoxHeight + 0.1F, 0.0F);
            matrixStackIn.rotate(Axis.ZP.rotationDegrees(180.0F));
        }
    }

    private static float getFacingAngle(Direction facingIn) {
        return switch (facingIn) {
            case SOUTH -> 90.0F;
            case NORTH -> 270.0F;
            case EAST -> 180.0F;
            default -> 0.0F;
        };
    }
}
