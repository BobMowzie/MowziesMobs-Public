package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.entity.umvuthana.EntityUmvuthana;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.ilexiconn.llibrary.client.util.ClientUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public class UmvuthanaSunLayer extends MowzieGeoLayer<EntityUmvuthana> {
    private static final Identifier SUN_TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/particle/sun_no_glow.png");

    public UmvuthanaSunLayer(GeoRenderer<EntityUmvuthana, Void, LivingEntityRenderState> entityRendererIn, EntityRendererProvider.Context context) {
        super(entityRendererIn);
    }

    @Override
    protected void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, EntityUmvuthana animatable, float partialTick) {
        MowzieGeoModel<EntityUmvuthana> model = (MowzieGeoModel<EntityUmvuthana>) getGeoModel();
        MowzieGeoBone head = model.getMowzieBone("head");
        if (head != null && !head.isHidden()) {
            renderSun(animatable, renderTasks, new Matrix4f(head.getPose()), renderPassInfo.packedLight(), partialTick);
        }
    }

    private void renderSun(EntityUmvuthana animatable, SubmitNodeCollector renderTasks, Matrix4f matrix4f, int packedLight, float partialTick) {
        Vector4f vecTranslation = new Vector4f(0, 0, 0, 1);
        vecTranslation.mul(matrix4f);
        PoseStack newPoseStack = new PoseStack();
        newPoseStack.translate(vecTranslation.x(), vecTranslation.y(), vecTranslation.z());
        Vector4f vecScale = new Vector4f(1, 0, 0, 1);
        vecScale.mul(matrix4f);
        float scale = (float) new Vec3(vecScale.x() - vecTranslation.x(), vecScale.y() - vecTranslation.y(), vecScale.z() - vecTranslation.z()).length();
        newPoseStack.scale(scale, scale, scale);
        newPoseStack.rotate(Minecraft.getInstance().gameRenderer.mainCamera().rotation());
        float time = animatable.tickCount + partialTick;
        renderTasks.submitCustomGeometry(newPoseStack, RenderTypes.entityTranslucent(SUN_TEXTURE, true), (pose, builder) -> drawSun(pose.pose(), new Matrix3f(), builder, packedLight, time));
    }

    private void drawSun(Matrix4f matrix4f, Matrix3f matrix3f, VertexConsumer builder, int packedLightIn, float time) {
        float sunRadius = 1.2f + (float) Math.sin(time * 4) * 0.085f;
        this.drawVertex(matrix4f, matrix3f, builder, -sunRadius, -sunRadius, 0, 0, 0, 1, packedLightIn);
        this.drawVertex(matrix4f, matrix3f, builder, -sunRadius, sunRadius, 0, 0, 1, 1, packedLightIn);
        this.drawVertex(matrix4f, matrix3f, builder, sunRadius, sunRadius, 0, 1, 1, 1, packedLightIn);
        this.drawVertex(matrix4f, matrix3f, builder, sunRadius, -sunRadius, 0, 1, 0, 1, packedLightIn);
    }

    public void drawVertex(Matrix4f matrix, Matrix3f normals, VertexConsumer vertexBuilder, float offsetX, float offsetY, float offsetZ, float textureX, float textureY, float alpha, int packedLightIn) {
        VertexConsumer consumer = vertexBuilder.addVertex(matrix, offsetX, offsetY, offsetZ).setColor(1f, 1f, 1f, 1.0f).setUv(textureX, textureY).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880);
        ClientUtils.transformNormals(consumer, normals, 1, 1, 1);
    }

}
