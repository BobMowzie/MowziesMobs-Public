package com.bobmowzie.mowziesmobs.client.model.tools;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import org.jetbrains.annotations.Nullable;

/**
 * Absolute pose override for a vanilla {@link ModelPart}: while set, the part draws at this pose instead of its own
 * transform. 26.x seals {@code ModelPart}, so {@code ModelPartMixin} carries the pose instead of a subclass.
 */
public final class ModelPartMatrix {
    public interface Access {
        @Nullable PoseStack.Pose mowziesMobs$getWorldPose();

        void mowziesMobs$setWorldPose(@Nullable PoseStack.Pose pose);
    }

    private ModelPartMatrix() {
    }

    public static void setWorldPose(ModelPart part, @Nullable PoseStack.Pose pose) {
        if ((Object) part instanceof Access access) access.mowziesMobs$setWorldPose(pose);
    }

    @Nullable
    public static PoseStack.Pose getWorldPose(ModelPart part) {
        return (Object) part instanceof Access access ? access.mowziesMobs$getWorldPose() : null;
    }
}
