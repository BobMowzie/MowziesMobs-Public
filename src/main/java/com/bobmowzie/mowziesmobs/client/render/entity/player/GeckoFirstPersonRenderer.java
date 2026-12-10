package com.bobmowzie.mowziesmobs.client.render.entity.player;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelGeckoPlayerFirstPerson;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieAnimationState;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoEntityRenderer.BonePose;
import com.bobmowzie.mowziesmobs.mixin.client.FirstPersonHandsAndItemsRendererInvoker;
import com.bobmowzie.mowziesmobs.server.ability.Ability;
import com.bobmowzie.mowziesmobs.server.ability.AbilitySection;
import com.bobmowzie.mowziesmobs.server.ability.PlayerAbility;
import com.bobmowzie.mowziesmobs.server.capability.AbilityData;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/** Draws the animated first person arms; the held items and plain arms go through vanilla's hand renderer. */
public class GeckoFirstPersonRenderer {
    public static GeckoPlayer.GeckoPlayerFirstPerson GECKO_PLAYER_FIRST_PERSON;

    private final ModelGeckoPlayerFirstPerson geoModel;
    private final GeckoPlayerGeoRenderer geoRenderer;

    boolean mirror;

    public Vec3 particleEmitterRoot;

    private GeckoPlayer animatable;
    private RenderType renderType;
    private int packedLight;

    public GeckoFirstPersonRenderer(ModelGeckoPlayerFirstPerson geoModel) {
        this.geoModel = geoModel;
        this.geoRenderer = new GeckoPlayerGeoRenderer(geoModel, this::submitPosed);
    }

    public void renderItemInFirstPerson(AbstractClientPlayer player, float pitch, float partialTicks, InteractionHand handIn, float swingProgress, ItemStack stack, float equippedProgress, PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int combinedLightIn, GeckoPlayer geckoPlayer, PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState) {
        boolean flag = handIn == InteractionHand.MAIN_HAND;
        HumanoidArm handside = flag ? player.getMainArm() : player.getMainArm().getOpposite();
        mirror = player.getMainArm() == HumanoidArm.LEFT;

        if (flag) {
            this.geoModel.setTextureFromPlayer(player);
            animatable = geckoPlayer;
            renderType = RenderTypes.entityTranslucentCull(player.getSkin().body().texturePath());
            packedLight = combinedLightIn;
            matrixStackIn.pushPose();
            matrixStackIn.translate(0, -2, -1);
            geoRenderer.performRenderPass(geckoPlayer, null, matrixStackIn, bufferIn, Minecraft.getInstance().gameRenderer.gameRenderState().levelRenderState.cameraRenderState, combinedLightIn, partialTicks);
            matrixStackIn.popPose();
            animatable = null;
        }

        PlayerAbility.HandDisplay handDisplay = PlayerAbility.HandDisplay.DEFAULT;
        float offHandEquipProgress = 0.0f;
        boolean stackOverridden = false;
        AbilityData data = DataHandler.getData(player, DataHandler.ABILITY_DATA);
        if (data.getActiveAbility() != null) {
            Ability<?>ability = data.getActiveAbility();
            if (ability instanceof PlayerAbility playerAbility) {
                ItemStack stackOverride = flag ? playerAbility.heldItemMainHandOverride() : playerAbility.heldItemOffHandOverride();
                if (stackOverride != null) {
                    stack = stackOverride;
                    stackOverridden = true;
                }

                handDisplay = flag ? playerAbility.getFirstPersonMainHandDisplay() : playerAbility.getFirstPersonOffHandDisplay();
            }

            if (ability.getCurrentSection().sectionType == AbilitySection.AbilitySectionType.STARTUP)
                offHandEquipProgress = Mth.clamp(1f - (ability.getTicksInSection() + partialTicks) / 5f, 0f, 1f);
            else if (ability.getCurrentSection().sectionType == AbilitySection.AbilitySectionType.RECOVERY && ability.getCurrentSection() instanceof AbilitySection.AbilitySectionDuration)
                offHandEquipProgress = Mth.clamp((ability.getTicksInSection() + partialTicks - ((AbilitySection.AbilitySectionDuration)ability.getCurrentSection()).duration + 5) / 5f, 0f, 1f);
        }

        if (geoModel.isInitialized()) {
            FirstPersonHandsAndItemsRendererInvoker vanillaRenderer = (FirstPersonHandsAndItemsRendererInvoker) Minecraft.getInstance().gameRenderer.firstPersonHandsAndItemsRenderer;
            if (handDisplay != PlayerAbility.HandDisplay.DONT_RENDER) {
                int sideMult = handside == HumanoidArm.RIGHT ? -1 : 1;
                if (mirror) handside = handside.getOpposite();
                String sideName = handside == HumanoidArm.RIGHT ? "Right" : "Left";
                String boneName = sideName + "Arm";
                MowzieGeoBone bone = this.geoModel.getMowzieBone(boneName);

                PoseStack newMatrixStack = new PoseStack();

                float fixedPitchController = 1f - this.geoModel.getControllerValueInverted("FixedPitchController" + sideName);
                newMatrixStack.rotate(new Quaternionf(Axis.XP.rotationDegrees(pitch * fixedPitchController)));

                newMatrixStack.last().normal().mul(bone.getWorldSpaceNormal());
                newMatrixStack.last().pose().mul(bone.getWorldSpaceMatrix());
                newMatrixStack.translate(sideMult * 0.547, 0.7655, 0.625);

                if (mirror) handside = handside.getOpposite();

                if (stack.isEmpty() && !flag && handDisplay == PlayerAbility.HandDisplay.FORCE_RENDER && !player.isInvisible()) {
                    newMatrixStack.translate(0, -1 * offHandEquipProgress, 0);
                    vanillaRenderer.mowziesMobs$renderPlayerArm(newMatrixStack, bufferIn, combinedLightIn, 0.0f, 0.0f, handside, playerState);
                } else {
                    // 26.x draws the item resolved at extract; an ability's stand-in item is resolved here instead.
                    if (stackOverridden) {
                        boolean rightHand = handside == HumanoidArm.RIGHT;
                        Minecraft.getInstance().getItemModelResolver().updateForLiving(flag ? handsState.mainHandRenderState : handsState.offHandRenderState, stack, rightHand ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND, player);
                    }
                    vanillaRenderer.mowziesMobs$submitArmWithItem(playerState, handsState, partialTicks, pitch, handIn, 0.0f, stack, 0.0f, newMatrixStack, bufferIn, combinedLightIn);
                }
            }

            PoseStack toWorldSpace = new PoseStack();
            toWorldSpace.translate(player.getX(), player.getY() + player.getEyeHeight(), player.getZ());
            MowzieGeoBone particleEmitterRootBone = geoModel.getMowzieBone("ParticleEmitterRoot");
            Vector4f emitterRootPos = new Vector4f(0, 0, 0, 1);
            emitterRootPos.mul(particleEmitterRootBone.getWorldSpaceMatrix());
            emitterRootPos.mul(toWorldSpace.last().pose());
            particleEmitterRoot = new Vec3(emitterRootPos.x(), emitterRootPos.y(), emitterRootPos.z());
        }
    }

    private void submitPosed(RenderPassInfo<GeoRenderState> renderPassInfo, OrderedSubmitNodeCollector renderTasks) {
        PoseStack poseStack = renderPassInfo.poseStack();
        List<BonePose> poses = new ArrayList<>();
        renderPassInfo.renderPosed(() -> {
            List<MowzieGeoBone> roots = geoModel.prepareBones(renderPassInfo.model());
            long instanceId = renderPassInfo.renderState().getOrDefaultGeckolibData(DataTickets.ANIMATABLE_INSTANCE_ID, 0L);
            geoModel.setCustomAnimations(animatable, instanceId, new MowzieAnimationState<>(animatable, renderPassInfo.renderState()));
            for (MowzieGeoBone root : roots) {
                GeckoPlayerGeoRenderer.poseBone(poseStack, root, mirror, poses, GeckoFirstPersonRenderer::recordBone);
            }
        });
        MowzieGeoEntityRenderer.submitBonePoses(renderPassInfo, renderTasks, renderType, poses, packedLight, OverlayTexture.NO_OVERLAY, -1);
    }

    private static void recordBone(MowzieGeoBone bone, PoseStack poseStack) {
        String name = bone.getName();
        if (!name.equals("LeftArm") && !name.equals("RightArm") && !name.equals("ParticleEmitterRoot")) return;
        PoseStack.Pose entry = poseStack.last();
        bone.setWorldSpaceNormal(new Matrix3f(entry.normal()));
        bone.setWorldSpaceMatrix(new Matrix4f(entry.pose()));
    }

    public void setSmallArms() {
        this.geoModel.setUseSmallArms(true);
    }

    public ModelGeckoPlayerFirstPerson getAnimatedPlayerModel() {
        return this.geoModel;
    }
}
