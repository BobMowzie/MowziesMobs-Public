package com.bobmowzie.mowziesmobs.client.render.block;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.LayerHandler;
import com.bobmowzie.mowziesmobs.client.model.tools.MathUtils;
import com.bobmowzie.mowziesmobs.server.block.entity.GongBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class GongRenderer implements BlockEntityRenderer<GongBlockEntity, GongRenderer.GongRenderState> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/block/gong.png");
    private final ModelPart gongBase;
    private final ModelPart chain;

    public GongRenderer(BlockEntityRendererProvider.Context context) {
        ModelPart modelpart = context.bakeLayer(LayerHandler.GONG_LAYER);
        this.gongBase = modelpart.getChild("root");
        this.chain = gongBase.getChild("chain");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        PartDefinition root = partdefinition.addOrReplaceChild("root", CubeListBuilder.create().texOffs(88, 46).addBox(-35.75F, -23.25F, 5.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(112, 16).addBox(0.25F, -57.25F, 7.0F, 4.0F, 34.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(48, 32).addBox(-1.75F, -59.25F, 5.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(88, 46).addBox(-1.75F, -23.25F, 5.0F, 8.0F, 8.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(112, 16).addBox(-33.75F, -57.25F, 7.0F, 4.0F, 34.0F, 4.0F, new CubeDeformation(0.0F))
                .texOffs(48, 32).addBox(-35.75F, -59.25F, 5.0F, 8.0F, 2.0F, 8.0F, new CubeDeformation(0.0F))
                .texOffs(0, 16).addBox(-37.75F, -56.25F, 7.5F, 46.0F, 2.0F, 3.0F, new CubeDeformation(0.0F))
                .texOffs(0, 0).addBox(-38.75F, -63.25F, 3.0F, 48.0F, 4.0F, 12.0F, new CubeDeformation(0.0F))
                .texOffs(48, 21).addBox(-27.75F, -59.25F, 8.5F, 26.0F, 3.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(14.75F, 39.25F, -8.5F));

        PartDefinition chain = root.addOrReplaceChild("chain", CubeListBuilder.create().texOffs(48, 24).addBox(-11.0F, 0.0F, 0.0F, 22.0F, 8.0F, 0.0F, new CubeDeformation(0.0F)), PartPose.offset(-14.75F, -54.25F, 8.5F));

        PartDefinition gong = chain.addOrReplaceChild("gong", CubeListBuilder.create().texOffs(0, 21).addBox(-11.75F, -11.75F, -1.0F, 22.0F, 22.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(108, 4).addBox(-3.75F, -3.75F, -1.0F, 6.0F, 6.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(48, 42).addBox(-9.75F, -9.75F, -1.0F, 18.0F, 18.0F, 2.0F, new CubeDeformation(0.0F))
                .texOffs(0, 45).addBox(-9.75F, -9.75F, -0.5F, 18.0F, 18.0F, 1.0F, new CubeDeformation(0.0F)), PartPose.offset(0.75F, 19.75F, 0.0F));

        return LayerDefinition.create(meshdefinition, 128, 64);
    }

    @Override
    public GongRenderState createRenderState() {
        return new GongRenderState();
    }

    @Override
    public void extractRenderState(GongBlockEntity entity, GongRenderState state, float delta, Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(entity, state, delta, cameraPos, breakProgress);
        state.facingX = entity.facing.getAxis() == Direction.Axis.X;

        float f = (float)entity.ticks + delta;
        float f1 = 0.0F;
        if (entity.shaking) {
            float f3 = Mth.sin(f / (float)Math.PI) / (4.0F + f / 2.0F);
            if (entity.clickDirection == Direction.NORTH) {
                f1 = f3;
            } else if (entity.clickDirection == Direction.SOUTH) {
                f1 = -f3;
            } else if (entity.clickDirection == Direction.EAST) {
                f1 = f3;
            } else if (entity.clickDirection == Direction.WEST) {
                f1 = -f3;
            }
        }
        state.chainRot = f1;
    }

    @Override
    public void submit(GongRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        poseStack.pushPose();
        poseStack.translate(0.5, 1.485, 0.5);
        poseStack.rotate(MathUtils.quatFromRotationXYZ(0, 0, 180, true));
        if (state.facingX) {
            poseStack.rotate(MathUtils.quatFromRotationXYZ(0, 90, 0, true));
        }

        MowzieRenderUtils.submitGeometry(collector, poseStack, RenderTypes.entityCutout(TEXTURE), (drawStack, vertexconsumer) -> {
            this.chain.xRot = state.chainRot;
            this.gongBase.render(drawStack, vertexconsumer, state.lightCoords, OverlayTexture.NO_OVERLAY);
        });
        poseStack.popPose();
    }

    // 26.x has no per-block-entity render bounds; the gong reaches a block to each side and two up, so skip culling.
    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    public static class GongRenderState extends BlockEntityRenderState {
        public boolean facingX;
        public float chainRot;
    }
}
