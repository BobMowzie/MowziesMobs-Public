package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.platform.event.InputEvent;
import com.bobmowzie.mowziesmobs.platform.event.MMClientEvents;
import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import com.bobmowzie.mowziesmobs.platform.event.PlayerInteractEvent;
import com.bobmowzie.mowziesmobs.platform.event.RenderFrameEvent;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow public @Nullable LocalPlayer player;
    @Shadow public @Nullable HitResult hitResult;
    @Shadow @Final public Options options;

    @Shadow public abstract DeltaTracker getDeltaTracker();

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void mowziesMobs$onLeftClickEmpty(CallbackInfoReturnable<Boolean> cir) {
        MMClientEvents.INTERACTION_KEY.post(new InputEvent.InteractionKeyMappingTriggered(options.keyAttack));
        if (player != null && mowziesMobs$aimingAtNothing()) {
            MMEvents.LEFT_CLICK_EMPTY.post(new PlayerInteractEvent.LeftClickEmpty(player));
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void mowziesMobs$onRightClickEmpty(CallbackInfo ci) {
        MMClientEvents.INTERACTION_KEY.post(new InputEvent.InteractionKeyMappingTriggered(options.keyUse));
        if (player != null && mowziesMobs$aimingAtNothing() && player.getMainHandItem().isEmpty()) {
            MMEvents.RIGHT_CLICK_EMPTY.post(new PlayerInteractEvent.RightClickEmpty(player, InteractionHand.MAIN_HAND));
        }
    }

    @Inject(method = "continueAttack", at = @At("HEAD"))
    private void mowziesMobs$onContinueAttack(boolean leftClick, CallbackInfo ci) {
        if (leftClick && hitResult != null && hitResult.getType() == HitResult.Type.BLOCK) {
            MMClientEvents.INTERACTION_KEY.post(new InputEvent.InteractionKeyMappingTriggered(options.keyAttack));
        }
    }

    // NeoForge fires Pre before the camera update, which 26.x moved into GameRenderer.update.
    @Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;update(Lnet/minecraft/client/DeltaTracker;)V"))
    private void mowziesMobs$onRenderFramePre(boolean advanceGameTime, CallbackInfo ci) {
        MMClientEvents.RENDER_FRAME_PRE.post(new RenderFrameEvent.Pre(getDeltaTracker()));
    }

    @Inject(method = "renderFrame", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/GameRenderer;render()V", shift = At.Shift.AFTER))
    private void mowziesMobs$onRenderFramePost(boolean advanceGameTime, CallbackInfo ci) {
        MMClientEvents.RENDER_FRAME_POST.post(new RenderFrameEvent.Post(getDeltaTracker()));
    }

    @org.spongepowered.asm.mixin.Unique
    private boolean mowziesMobs$aimingAtNothing() {
        return hitResult == null || hitResult.getType() == HitResult.Type.MISS;
    }
}
