package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import com.bobmowzie.mowziesmobs.server.entity.MowzieGeckoEntity;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class GeckoSunblockLayer<T extends MowzieGeckoEntity> extends MowzieGeoLayer<T> {
    private static final Identifier SUNBLOCK_ARMOR = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/sunblock_glow.png");

    public GeckoSunblockLayer(GeoRenderer<T, Void, LivingEntityRenderState> entityRendererIn, EntityRendererProvider.Context context) {
        super(entityRendererIn);
    }

    @Override
    protected void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, T animatable, float partialTick) {
        if (DataHandler.getData(animatable, DataHandler.LIVING_DATA).getHasSunblock()) {
            float f = (float) animatable.tickCount + partialTick;
            RenderType renderTypeSwirl = RenderTypes.energySwirl(this.getTextureLocation(), this.xOffset(f), f * 0.01F);
            reRender(renderPassInfo, renderTasks, renderTypeSwirl, renderPassInfo.packedLight(), OverlayTexture.NO_OVERLAY, ARGB.colorFromFloat(1, 1, 1, 0.1f));
        }
    }

    protected float xOffset(float p_225634_1_) {
        return p_225634_1_ * 0.02F;
    }

    protected Identifier getTextureLocation() {
        return SUNBLOCK_ARMOR;
    }
}
