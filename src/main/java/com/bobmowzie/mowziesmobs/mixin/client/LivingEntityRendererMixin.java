package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.client.ClientEventHandler;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoPlayer;
import com.bobmowzie.mowziesmobs.client.render.entity.player.GeckoRenderPlayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.player.Player;
import com.bobmowzie.mowziesmobs.client.render.MMRenderStateData;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("HEAD"))
    private void mowziesMobs$freezePose(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        ClientEventHandler.onRenderLiving(entity);
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void mowziesMobs$extractMowzieData(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo ci) {
        state.setData(MMRenderStateData.FROZEN, DataHandler.getData(entity, DataHandler.FROZEN_DATA).getFrozen());
        state.setData(MMRenderStateData.SUNBLOCK, DataHandler.getData(entity, DataHandler.LIVING_DATA).getHasSunblock());
        ClientEventHandler.onRenderLivingState(entity, state);
        if (state instanceof AvatarRenderState && entity instanceof Player player) {
            state.setData(MMRenderStateData.GECKO_PLAYER, ClientEventHandler.geckoPlayerToRender(player));
            state.setData(MMRenderStateData.GECKO_PLAYER_POSES, null);
        }
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$submitGeckoPlayer(LivingEntityRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera, CallbackInfo ci) {
        if ((Object) this instanceof GeckoRenderPlayer || !(state instanceof AvatarRenderState avatarState)) return;
        GeckoPlayer.GeckoPlayerThirdPerson geckoPlayer = state.getData(MMRenderStateData.GECKO_PLAYER);
        if (geckoPlayer == null) return;
        geckoPlayer.getPlayerRenderer().submitGecko(avatarState, poseStack, collector, camera, geckoPlayer);
        ci.cancel();
    }
}
