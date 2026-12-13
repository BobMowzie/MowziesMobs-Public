package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieLivingRenderState;
import com.ilexiconn.llibrary.client.model.tools.BasicModelBase;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Mob;

/** {@link MobRenderer} for LLibrary-model mobs, keeping upstream's entity-typed hooks. */
public abstract class MowzieMobRenderer<T extends Mob, M extends BasicModelBase<T>> extends MobRenderer<T, MowzieLivingRenderState<T>, M> {
    protected MowzieMobRenderer(EntityRendererProvider.Context context, M model, float shadowRadius) {
        super(context, model, shadowRadius);
    }

    public abstract Identifier getTextureLocation(T entity);

    @Override
    public Identifier getTextureLocation(MowzieLivingRenderState<T> state) {
        return getTextureLocation(state.entity);
    }

    @Override
    public MowzieLivingRenderState<T> createRenderState() {
        return new MowzieLivingRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, MowzieLivingRenderState<T> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.partialTick = partialTick;
        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;
        float ageInTicks = state.ageInTicks;
        float netHeadYaw = state.yRot;
        float headPitch = state.xRot;
        M renderModel = model;
        state.modelPoser = () -> {
            renderModel.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
            renderModel.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        };
    }

    @Override
    public void submit(MowzieLivingRenderState<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        // Layers read bone transforms while submitting; the draw itself re-poses through setupAnim.
        state.modelPoser.run();
        super.submit(state, poseStack, collector, camera);
    }
}
