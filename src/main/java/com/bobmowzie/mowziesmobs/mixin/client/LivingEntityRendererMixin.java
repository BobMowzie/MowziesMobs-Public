package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.client.ClientEventHandler;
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
    }
}
