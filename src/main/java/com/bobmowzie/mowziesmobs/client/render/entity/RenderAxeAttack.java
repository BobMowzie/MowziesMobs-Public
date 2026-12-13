package com.bobmowzie.mowziesmobs.client.render.entity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelAxeAttack;
import com.bobmowzie.mowziesmobs.server.config.ConfigHandler;
import com.bobmowzie.mowziesmobs.server.entity.effects.EntityAxeAttack;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.AxisAngle4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class RenderAxeAttack extends MowzieEntityRenderer<EntityAxeAttack> {
    public static Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/wroughtnaut.png");

    ModelAxeAttack model;

    public RenderAxeAttack(EntityRendererProvider.Context mgr) {
        super(mgr);
        model = new ModelAxeAttack();
    }

    public Identifier getTextureLocation(EntityAxeAttack entity) {
        return TEXTURE;
    }

    @Override
    public void render(EntityAxeAttack axe, float entityYaw, float delta, PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn) {
        if (!ConfigHandler.CLIENT.customPlayerAnims.get()) {
            Player player = Minecraft.getInstance().player;
            if (player != null && player == axe.getCaster()) {
                matrixStackIn.pushPose();
                Vec3 prevAxePos = new Vec3(axe.xOld, axe.yOld, axe.zOld);
                Vec3 prevPlayerPos = new Vec3(player.xOld, player.yOld, player.zOld);
                Vec3 axePos = prevAxePos.add(axe.position().subtract(prevAxePos).scale(delta));
                Vec3 playerPos = prevPlayerPos.add(player.position().subtract(prevPlayerPos).scale(delta));
                Vec3 deltaPos = axePos.subtract(playerPos).scale(-1);
                matrixStackIn.translate(deltaPos.x(), deltaPos.y(), deltaPos.z());
                matrixStackIn.rotate(new Quaternionf(new AxisAngle4f(player.getYRot() * (float) Math.PI/180f, new Vector3f(0, -1, 0))));
                MowzieRenderUtils.submitGeometry(collector, matrixStackIn, RenderTypes.entitySolid(TEXTURE), (drawStack, ivertexbuilder) -> {
                    model.setupAnim(axe, 0, 0, axe.tickCount + delta, 0, 0);
                    model.renderModel(drawStack, ivertexbuilder, packedLightIn, OverlayTexture.NO_OVERLAY, -1);
                });
                matrixStackIn.popPose();
            }
        }
    }
}
