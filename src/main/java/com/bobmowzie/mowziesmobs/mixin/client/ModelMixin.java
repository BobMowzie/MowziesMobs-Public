package com.bobmowzie.mowziesmobs.mixin.client;

import com.ilexiconn.llibrary.client.model.tools.BasicModelBase;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Model.class)
public abstract class ModelMixin {
    @Inject(method = "renderToBuffer", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$renderLLibraryModel(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay, int color, CallbackInfo ci) {
        if ((Object) this instanceof BasicModelBase<?> model) {
            model.renderModel(poseStack, buffer, packedLight, packedOverlay, color);
            ci.cancel();
        }
    }
}
