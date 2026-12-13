package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.client.model.tools.ModelPartMatrix;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin implements ModelPartMatrix.Access {
    @Unique
    private PoseStack.@Nullable Pose mowziesMobs$worldPose;

    @Override
    public PoseStack.@Nullable Pose mowziesMobs$getWorldPose() {
        return mowziesMobs$worldPose;
    }

    @Override
    public void mowziesMobs$setWorldPose(PoseStack.@Nullable Pose pose) {
        mowziesMobs$worldPose = pose;
    }

    @Inject(method = "translateAndRotate", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$useWorldPose(PoseStack poseStack, CallbackInfo ci) {
        if (mowziesMobs$worldPose == null) return;
        poseStack.last().set(mowziesMobs$worldPose);
        ci.cancel();
    }
}
