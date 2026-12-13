package com.ilexiconn.llibrary.client.model.tools;

import com.bobmowzie.mowziesmobs.client.render.entity.state.MowzieLivingRenderState;
import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * LLibrary models draw their own boxes, so the vanilla root stays empty. {@code ModelMixin} routes
 * {@code Model.renderToBuffer} (final in 26.x) to {@link #renderModel}; {@link #setupAnim(EntityRenderState)}
 * runs the pose captured by the renderer, because vanilla poses and draws a model at render time, not at submit.
 */
public abstract class BasicModelBase<T extends Entity> extends EntityModel<EntityRenderState> {
    public int textureWidth = 64;
    public int textureHeight = 32;
    public final List<BasicModelRenderer> boxList = Lists.newArrayList();

    protected BasicModelBase() {
        this(RenderTypes::entityCutout);
    }

    protected BasicModelBase(Function<Identifier, RenderType> renderType) {
        super(new ModelPart(List.of(), Map.of()), renderType);
    }

    public void accept(BasicModelRenderer modelRenderer) {
        boxList.add(modelRenderer);
    }

    public abstract void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch);

    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
    }

    public abstract void renderModel(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color);

    /** Submits this model posed for {@code state}'s entity, for layers that draw a second model over the parent's. */
    public static <E extends LivingEntity> void submitPosed(BasicModelBase<? super E> model, MowzieLivingRenderState<E> state, PoseStack poseStack, SubmitNodeCollector collector, RenderType renderType, int packedLight, int packedOverlay, int color) {
        E entity = state.entity;
        float limbSwing = state.walkAnimationPos;
        float limbSwingAmount = state.walkAnimationSpeed;
        float partialTick = state.partialTick;
        float ageInTicks = state.ageInTicks;
        float netHeadYaw = state.yRot;
        float headPitch = state.xRot;
        collector.submitCustomGeometry(poseStack, renderType, (pose, buffer) -> {
            model.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
            model.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            PoseStack drawStack = new PoseStack();
            drawStack.last().set(pose);
            model.renderModel(drawStack, buffer, packedLight, packedOverlay, color);
        });
    }

    @Override
    public void setupAnim(EntityRenderState state) {
        if (state instanceof MowzieLivingRenderState<?> mowzieState) {
            mowzieState.modelPoser.run();
        }
    }
}
