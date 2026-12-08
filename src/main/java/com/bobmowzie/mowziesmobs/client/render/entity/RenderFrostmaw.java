package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieLivingRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelFrostmaw;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.ItemLayer;
import com.bobmowzie.mowziesmobs.server.entity.frostmaw.EntityFrostmaw;
import com.bobmowzie.mowziesmobs.server.item.ItemHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

/**
 * Created by BobMowzie on 5/8/2017.
 */
public class RenderFrostmaw extends MowzieMobRenderer<EntityFrostmaw, ModelFrostmaw<EntityFrostmaw>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/frostmaw.png");

    public RenderFrostmaw(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelFrostmaw<>(), 3.5f);
        addLayer(new ItemLayer<>(this, getModel().iceCrystalHand, ItemHandler.ICE_CRYSTAL.get().getDefaultInstance(), ItemDisplayContext.GROUND));
        addLayer(new ItemLayer<>(this, getModel().iceCrystal, ItemHandler.ICE_CRYSTAL.get().getDefaultInstance(), ItemDisplayContext.GROUND));
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EntityFrostmaw entity) {
        return RenderFrostmaw.TEXTURE;
    }

    @Override
    public void submit(MowzieLivingRenderState<EntityFrostmaw> state, PoseStack matrixStackIn, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, matrixStackIn, collector, camera);
        EntityFrostmaw entity = state.entity;
        float entityYaw = Mth.rotLerp(state.partialTick, entity.yRotO, entity.getYRot());
        if (entity.getAnimation() == EntityFrostmaw.SWIPE_ANIMATION || entity.getAnimation() == EntityFrostmaw.SWIPE_TWICE_ANIMATION || entity.getAnimation() == EntityFrostmaw.ICE_BREATH_ANIMATION || entity.getAnimation() == EntityFrostmaw.ICE_BALL_ANIMATION || !entity.getActive()) {
            Vec3 rightHandPos = MowzieRenderUtils.getWorldPosFromModel(entity, entityYaw, model.rightHandSocket);
            Vec3 leftHandPos = MowzieRenderUtils.getWorldPosFromModel(entity, entityYaw, model.leftHandSocket);
            Vec3 mouthPos = MowzieRenderUtils.getWorldPosFromModel(entity, entityYaw, model.mouthSocket);
            entity.setSocketPosArray(0, rightHandPos);
            entity.setSocketPosArray(1, leftHandPos);
            entity.setSocketPosArray(2, mouthPos);
        }
    }
}
