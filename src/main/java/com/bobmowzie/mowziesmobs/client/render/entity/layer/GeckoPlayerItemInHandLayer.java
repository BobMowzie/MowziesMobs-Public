package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoRenderPlayer;
import com.bobmowzie.mowziesmobs.server.ability.Ability;
import com.bobmowzie.mowziesmobs.server.ability.PlayerAbility;
import com.bobmowzie.mowziesmobs.server.capability.AbilityData;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class GeckoPlayerItemInHandLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private GeckoRenderPlayer renderPlayerAnimated;

    public GeckoPlayerItemInHandLayer(GeckoRenderPlayer entityRendererIn) {
        super(entityRendererIn);
        renderPlayerAnimated = entityRendererIn;
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, AvatarRenderState state, float yRot, float xRot) {
        if (!renderPlayerAnimated.getAnimatedPlayerModel().isInitialized()) return;
        Entity entity = Minecraft.getInstance().level == null ? null : Minecraft.getInstance().level.getEntity(state.id);
        if (!(entity instanceof LivingEntity entitylivingbaseIn)) return;
        boolean flag = entitylivingbaseIn.getMainArm() == HumanoidArm.RIGHT;
        ItemStack mainHandStack = entitylivingbaseIn.getMainHandItem();
        ItemStack offHandStack = entitylivingbaseIn.getOffhandItem();
        AbilityData abilityData = DataHandler.getData(entitylivingbaseIn, DataHandler.ABILITY_DATA);
        if (abilityData.getActiveAbility() != null) {
            Ability<?>ability = abilityData.getActiveAbility();
            if (ability instanceof PlayerAbility playerAbility) {
                mainHandStack = playerAbility.heldItemMainHandOverride() != null ? playerAbility.heldItemMainHandOverride() : mainHandStack;
                offHandStack = playerAbility.heldItemOffHandOverride() != null ? playerAbility.heldItemOffHandOverride() : offHandStack;
            }
        }
        ItemStack itemstack = flag ? offHandStack : mainHandStack;
        ItemStack itemstack1 = flag ? mainHandStack : offHandStack;
        if (!itemstack.isEmpty() || !itemstack1.isEmpty()) {
            this.renderArmWithItem(entitylivingbaseIn, itemstack1, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT, collector, packedLightIn, state.outlineColor);
            this.renderArmWithItem(entitylivingbaseIn, itemstack, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT, collector, packedLightIn, state.outlineColor);
        }
    }

    // The held item bones carry absolute poses, so upstream's baby scaling of the layer stack had no effect and is dropped.
    private void renderArmWithItem(LivingEntity entity, ItemStack itemStack, ItemDisplayContext transformType, HumanoidArm side, SubmitNodeCollector collector, int packedLightIn, int outlineColor) {
        if (!itemStack.isEmpty()) {
            String boneName = side == HumanoidArm.RIGHT ? "RightHeldItem" : "LeftHeldItem";
            MowzieGeoBone bone = renderPlayerAnimated.getAnimatedPlayerModel().getMowzieBone(boneName);
            PoseStack newMatrixStack = new PoseStack();
            newMatrixStack.last().normal().mul(bone.getWorldSpaceNormal());
            newMatrixStack.last().pose().mul(bone.getWorldSpaceMatrix());
            newMatrixStack.rotate(Axis.XP.rotationDegrees(-90.0F));
            ItemStackRenderState itemState = new ItemStackRenderState();
            renderPlayerAnimated.getItemModelResolver().updateForLiving(itemState, itemStack, transformType, entity);
            itemState.submit(newMatrixStack, collector, packedLightIn, OverlayTexture.NO_OVERLAY, outlineColor);
        }
    }
}
