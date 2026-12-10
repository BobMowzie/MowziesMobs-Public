package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.platform.event.MMClientEvents;
import com.bobmowzie.mowziesmobs.platform.event.RenderHandEvent;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonHandsAndItemsRendererMixin {
    // Listeners call submitArmWithItem themselves (GeckoFirstPersonRenderer); those calls must not post again.
    @Unique
    private static boolean mowziesMobs$posting;

    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$onRenderHand(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState handsState, float partialTick, float xRot, InteractionHand hand, float swingProgress, ItemStack stack, float equipProgress, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (mowziesMobs$posting) return;
        mowziesMobs$posting = true;
        try {
            if (MMClientEvents.RENDER_HAND.post(new RenderHandEvent(hand, poseStack, collector, packedLight, partialTick, xRot, swingProgress, equipProgress, stack, playerState, handsState)).isCanceled()) {
                ci.cancel();
            }
        } finally {
            mowziesMobs$posting = false;
        }
    }
}
