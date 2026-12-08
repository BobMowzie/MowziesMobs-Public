package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.client.model.tools.BlockModelRenderer;
import com.bobmowzie.mowziesmobs.client.render.MowzieRenderUtils;
import com.ilexiconn.llibrary.client.model.tools.AdvancedModelRenderer;
import com.ilexiconn.llibrary.client.model.tools.BasicModelRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;


/** Draws the {@link BlockModelRenderer}s of an LLibrary model as blocks. Upstream's unused layer wrapper is gone; only the helper is called. */
public class BlockLayer {
    public static void processModelRenderer(AdvancedModelRenderer modelRenderer, PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, int packedOverlayIn, float red, float green, float blue, float alpha) {
        if (modelRenderer.showModel) {
            if (modelRenderer instanceof BlockModelRenderer || !modelRenderer.childModels.isEmpty()) {
                matrixStackIn.pushPose();

                modelRenderer.translateRotate(matrixStackIn);
                if (!modelRenderer.isHidden() && modelRenderer instanceof BlockModelRenderer) {
                    BlockModelRenderer blockModelRenderer = (BlockModelRenderer) modelRenderer;
                    MowzieRenderUtils.submitBlock(blockModelRenderer.getBlockState(), matrixStackIn, collector, packedLightIn, packedOverlayIn);
                }

                // Render children
                for(BasicModelRenderer child : modelRenderer.childModels) {
                    if (child instanceof AdvancedModelRenderer) {
                        processModelRenderer((AdvancedModelRenderer) child, matrixStackIn, collector, packedLightIn, packedOverlayIn, red, green, blue, alpha);
                    }
                }

                matrixStackIn.popPose();
            }
        }
    }
}
