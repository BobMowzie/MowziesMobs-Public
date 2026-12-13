package com.bobmowzie.mowziesmobs.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public interface FirstPersonHandsAndItemsRendererInvoker {
    @Invoker("renderPlayerArm")
    void mowziesMobs$renderPlayerArm(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, float equipProgress, float swingProgress, HumanoidArm arm, PlayerRenderState playerState);

    @Invoker("submitArmWithItem")
    void mowziesMobs$submitArmWithItem(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, float partialTick, float xRot, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack poseStack, SubmitNodeCollector collector, int packedLight);
}
