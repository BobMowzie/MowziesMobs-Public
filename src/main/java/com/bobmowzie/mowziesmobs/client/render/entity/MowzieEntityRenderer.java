package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieEntityRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/** {@link EntityRenderer} keeping upstream's {@code render(entity, yaw, partialTick, ...)} shape for effect entities. */
public abstract class MowzieEntityRenderer<T extends Entity> extends EntityRenderer<T, MowzieEntityRenderState<T>> {
    protected MowzieEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public abstract void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, SubmitNodeCollector collector, int packedLight);

    @Override
    public MowzieEntityRenderState<T> createRenderState() {
        return new MowzieEntityRenderState<>();
    }

    @Override
    public void extractRenderState(T entity, MowzieEntityRenderState<T> state, float partialTick) {
        super.extractRenderState(entity, state, partialTick);
        state.entity = entity;
        state.partialTick = partialTick;
        state.entityYaw = Mth.lerp(partialTick, entity.yRotO, entity.getYRot());
    }

    @Override
    public void submit(MowzieEntityRenderState<T> state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        render(state.entity, state.entityYaw, state.partialTick, poseStack, collector, state.lightCoords);
        super.submit(state, poseStack, collector, camera);
    }
}
