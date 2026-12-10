package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.platform.event.MMClientEvents;
import com.bobmowzie.mowziesmobs.platform.event.ViewportEvent;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow @Final private static Vector3fc FORWARDS;
    @Shadow @Final private static Vector3fc UP;
    @Shadow @Final private static Vector3fc LEFT;
    @Shadow @Final private Vector3f forwards;
    @Shadow @Final private Vector3f up;
    @Shadow @Final private Vector3f left;
    @Shadow @Final private Quaternionf rotation;
    @Shadow private float xRot;
    @Shadow private float yRot;

    @Shadow protected abstract void setRotation(float yRot, float xRot);

    // Position is already set, so a third person camera keeps its distance from the unshaken angles, as with NeoForge.
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    private void mowziesMobs$computeCameraAngles(float partialTicks, CallbackInfo ci) {
        ViewportEvent.ComputeCameraAngles event = MMClientEvents.COMPUTE_CAMERA_ANGLES.post(new ViewportEvent.ComputeCameraAngles(yRot, xRot, 0));
        if (event.getYaw() == yRot && event.getPitch() == xRot && event.getRoll() == 0) return;
        setRotation(event.getYaw(), event.getPitch());
        if (event.getRoll() == 0) return;
        rotation.rotateZ(event.getRoll() * Mth.DEG_TO_RAD);
        FORWARDS.rotate(rotation, forwards);
        UP.rotate(rotation, up);
        LEFT.rotate(rotation, left);
    }
}
