package com.bobmowzie.mowziesmobs.client.render.entity.layer;

import com.bobmowzie.mowziesmobs.platform.MoonPhases;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.entity.elokosa.EntityElokosa;
import com.geckolib.renderer.base.GeoRenderer;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class ElokosaHandSymbolGeoLayer extends MowzieGeoLayer<EntityElokosa> {
    public ElokosaHandSymbolGeoLayer(GeoRenderer<EntityElokosa, Void, LivingEntityRenderState> entityRendererIn) {
        super(entityRendererIn);
    }

    private static Identifier getTexture(EntityElokosa animatable) {
        return switch (MoonPhases.of(animatable.level())) {
            case 0 -> MMCommon.resource("textures/entity/elokosa_paw_full.png");
            case 1, 7 -> MMCommon.resource("textures/entity/elokosa_paw_gibbous.png");
            case 2, 6 -> MMCommon.resource("textures/entity/elokosa_paw_half.png");
            default -> MMCommon.resource("textures/entity/elokosa_paw_crescent.png");
        };
    }

    @Override
    protected void submit(RenderPassInfo<LivingEntityRenderState> renderPassInfo, SubmitNodeCollector renderTasks, EntityElokosa animatable, float partialTick) {
        reRender(renderPassInfo, renderTasks, RenderTypes.entityTranslucent(getTexture(animatable)), renderPassInfo.packedLight(), renderPassInfo.packedOverlay(), -1);
    }
}
