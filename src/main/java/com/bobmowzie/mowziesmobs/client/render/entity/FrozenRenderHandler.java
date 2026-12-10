package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.render.entity.layer.MowzieGeoLayer;
import com.bobmowzie.mowziesmobs.server.entity.MowzieGeckoEntity;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import com.bobmowzie.mowziesmobs.client.render.MMRenderStateData;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import com.bobmowzie.mowziesmobs.platform.event.RenderHandEvent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.cache.model.BakedGeoModel;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.layer.GeoRenderLayer;

/**
 * Created by BobMowzie on 6/28/2017.
 */
public class FrozenRenderHandler {
    private static final Identifier FROZEN_TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/frozen.png");

    public static class LayerFrozen<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
        public LayerFrozen(RenderLayerParent<S, M> renderer) {
            super(renderer);
        }

        @Override
        public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, S state, float yRot, float xRot) {
            if (state.getDataOrDefault(MMRenderStateData.FROZEN, false)) {
                collector.order(1).submitModel(this.getParentModel(), state, matrixStackIn, RenderTypes.entityTranslucent(FROZEN_TEXTURE), packedLightIn, OverlayTexture.NO_OVERLAY, -1);
            }
        }
    }

    public static class GeckoLayerFrozen<T extends MowzieGeckoEntity> extends MowzieGeoLayer<T> {

        public GeckoLayerFrozen(GeoRenderer<T, Void, LivingEntityRenderState> entityRendererIn, EntityRendererProvider.Context context) {
            super(entityRendererIn);
        }

        @Override
        protected void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, T animatable, float partialTick) {
            if (DataHandler.getData(animatable, DataHandler.FROZEN_DATA).getFrozen()) {
                reRender(renderPassInfo, renderTasks, RenderTypes.entityTranslucent(FROZEN_TEXTURE), renderPassInfo.packedLight(), OverlayTexture.NO_OVERLAY, -1);
            }
        }
    }

    public static void onRenderHand(RenderHandEvent event) {
        event.getPoseStack().pushPose();
        Player player = Minecraft.getInstance().player;

        if (player != null) {
            if (DataHandler.getData(player, DataHandler.FROZEN_DATA).getFrozen()) {
                boolean isMainHand = event.getHand() == InteractionHand.MAIN_HAND;
                if (isMainHand && !player.isInvisible() && event.getItemStack().isEmpty()) {
                    HumanoidArm enumhandside = isMainHand ? player.getMainArm() : player.getMainArm().getOpposite();
                    renderArmFirstPersonFrozen(event.getPoseStack(), event.getSubmitNodeCollector(), event.getPackedLight(), event.getEquipProgress(), event.getSwingProgress(), enumhandside);
                    event.setCanceled(true);
                }
            }
        }

        event.getPoseStack().popPose();
    }

    /**
     * From ItemRenderer#renderArmFirstPerson
     * @param swingProgress
     * @param equippedProgress
     * @param side
     */
    private static void renderArmFirstPersonFrozen(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int combinedLightIn, float equippedProgress, float swingProgress, HumanoidArm side) {
        Minecraft mc = Minecraft.getInstance();
        EntityRenderDispatcher renderManager = mc.getEntityRenderDispatcher();
        boolean flag = side != HumanoidArm.LEFT;
        float f = flag ? 1.0F : -1.0F;
        float f1 = Mth.sqrt(swingProgress);
        float f2 = -0.3F * Mth.sin(f1 * (float)Math.PI);
        float f3 = 0.4F * Mth.sin(f1 * ((float)Math.PI * 2F));
        float f4 = -0.4F * Mth.sin(swingProgress * (float)Math.PI);
        matrixStackIn.translate(f * (f2 + 0.64000005F), f3 + -0.6F + equippedProgress * -0.6F, f4 + -0.71999997F);
        matrixStackIn.rotate(Axis.YP.rotationDegrees(f * 45.0F));
        float f5 = Mth.sin(swingProgress * swingProgress * (float)Math.PI);
        float f6 = Mth.sin(f1 * (float)Math.PI);
        matrixStackIn.rotate(Axis.YP.rotationDegrees(f * f6 * 70.0F));
        matrixStackIn.rotate(Axis.ZP.rotationDegrees(f * f5 * -20.0F));
        AbstractClientPlayer abstractclientplayerentity = mc.player;
        matrixStackIn.translate(f * -1.0F, 3.6F, 3.5D);
        matrixStackIn.rotate(Axis.ZP.rotationDegrees(f * 120.0F));
        matrixStackIn.rotate(Axis.XP.rotationDegrees(200.0F));
        matrixStackIn.rotate(Axis.YP.rotationDegrees(f * -135.0F));
        matrixStackIn.translate(f * 5.6F, 0.0D, 0.0D);
        if (!(renderManager.getRenderer(abstractclientplayerentity) instanceof AvatarRenderer<?> playerrenderer)) return;
        Identifier skin = abstractclientplayerentity.getSkin().body().texturePath();
        if (flag) {
            playerrenderer.renderRightHand(matrixStackIn, bufferIn, combinedLightIn, skin, abstractclientplayerentity.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE));
            matrixStackIn.scale(1.02f, 1.02f, 1.02f);
            renderRightArm(matrixStackIn, bufferIn, combinedLightIn, playerrenderer.getModel());
        } else {
            playerrenderer.renderLeftHand(matrixStackIn, bufferIn, combinedLightIn, skin, abstractclientplayerentity.isModelPartShown(PlayerModelPart.LEFT_SLEEVE));
            matrixStackIn.scale(1.02f, 1.02f, 1.02f);
            renderLeftArm(matrixStackIn, bufferIn, combinedLightIn, playerrenderer.getModel());
        }
    }

    public static void renderRightArm(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int combinedLightIn, PlayerModel model) {
        renderItem(matrixStackIn, bufferIn, combinedLightIn, model.rightArm, model.rightSleeve);
    }

    public static void renderLeftArm(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int combinedLightIn, PlayerModel model) {
        renderItem(matrixStackIn, bufferIn, combinedLightIn, model.leftArm, model.leftSleeve);
    }

    // 26.x sleeves are children of the arm, posed by renderRightHand/renderLeftHand just before.
    private static void renderItem(PoseStack matrixStackIn, SubmitNodeCollector bufferIn, int combinedLightIn, ModelPart rendererArmIn, ModelPart rendererArmwearIn) {
        matrixStackIn.pushPose();
        rendererArmIn.translateAndRotate(matrixStackIn);
        rendererArmwearIn.visible = true;
        rendererArmwearIn.xRot = 0.0F;
        bufferIn.submitModelPart(rendererArmwearIn, matrixStackIn, RenderTypes.entityTranslucent(FROZEN_TEXTURE), combinedLightIn, OverlayTexture.NO_OVERLAY, null, ARGB.colorFromFloat(0.8f, 1, 1, 1));
        matrixStackIn.popPose();
    }
}