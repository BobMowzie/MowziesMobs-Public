package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.entity.umvuthana.EntityUmvuthana;
import com.geckolib.renderer.GeoArmorRenderer;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Quaternionf;

import java.util.function.BiFunction;

/**
 * Draws the worn mask at a mask bone.
 * shortcut: only GeckoLib armour (the masks) is drawn; a vanilla helmet on an Umvuthana is not, unlike upstream. Umvuthana only ever wear masks in survival.
 */
public class UmvuthanaArmorLayer extends MowzieGeoLayer<EntityUmvuthana> {
    private final HumanoidModel<HumanoidRenderState> defaultBipedModel;
    private final String boneName;

    public UmvuthanaArmorLayer(GeoRenderer<EntityUmvuthana, Void, LivingEntityRenderState> entityRendererIn, EntityRendererProvider.Context context, String boneName) {
        super(entityRendererIn);
        defaultBipedModel = new HumanoidModel<>(context.bakeLayer(ModelLayers.PLAYER_ARMOR.head()));
        this.boneName = boneName;
    }

    @Override
    protected void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, EntityUmvuthana animatable, float partialTick) {
        MowzieGeoBone mask = ((MowzieGeoModel<EntityUmvuthana>) getGeoModel()).getMowzieBone(boneName);
        if (mask == null || mask.isHidden()) return;
        ItemStack itemStack = animatable.getItemBySlot(EquipmentSlot.HEAD);
        if (itemStack.isEmpty()) return;

        BiFunction<HumanoidRenderState, EquipmentSlot, HumanoidModel<HumanoidRenderState>> modelForSlot = (state, slot) -> defaultBipedModel;
        HumanoidRenderState armorState = new HumanoidRenderState();
        GeoArmorRenderer.captureRenderStates(armorState, animatable, partialTick, modelForSlot, slot -> new HumanoidRenderState());

        PoseStack poseStack = new PoseStack();
        poseStack.last().pose().set(mask.getPose());
        poseStack.last().normal().set(new Matrix3f(mask.getPose()).normal());
        poseStack.rotate((new Quaternionf()).rotationXYZ(0.0F, 0.0F, (float) Math.PI));
        poseStack.scale(1.511f, 1.511f, 1.511f);
        poseStack.translate(0, -0.55, 0.15);
        GeoArmorRenderer.tryRenderGeoArmorPiece(modelForSlot, poseStack, renderTasks, itemStack, EquipmentSlot.HEAD, renderPassInfo.packedLight(), armorState);
    }
}
