package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.render.MMRenderStateData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class SunblockLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {
    private static final Identifier SUNBLOCK_ARMOR = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/sunblock_glow.png");

    public SunblockLayer(RenderLayerParent<S, M> entityRendererIn) {
        super(entityRendererIn);
    }

    @Override
    public void submit(PoseStack matrixStackIn, SubmitNodeCollector collector, int packedLightIn, S state, float yRot, float xRot) {
        if (state.getDataOrDefault(MMRenderStateData.SUNBLOCK, false)) {
            float f = state.ageInTicks;
            collector.order(1).submitModel(this.getParentModel(), state, matrixStackIn, RenderTypes.energySwirl(this.getTextureLocation(), this.xOffset(f) % 1.0F, f * 0.01F % 1.0F), packedLightIn, OverlayTexture.NO_OVERLAY, ARGB.colorFromFloat(1, 1, 1, 0.1f));
        }
    }

    protected float xOffset(float p_225634_1_) {
        return p_225634_1_ * 0.02F;
    }

    protected Identifier getTextureLocation() {
        return SUNBLOCK_ARMOR;
    }
}
