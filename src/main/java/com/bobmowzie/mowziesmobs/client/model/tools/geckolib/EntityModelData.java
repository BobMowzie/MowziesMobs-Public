package com.bobmowzie.mowziesmobs.client.model.tools.geckolib;

/** GeckoLib 4's head-rotation data, gone in GeckoLib 5. Angles in degrees. */
public record EntityModelData(boolean isSitting, boolean isChild, float netHeadYaw, float headPitch) {
}
