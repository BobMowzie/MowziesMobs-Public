package com.bobmowzie.mowziesmobs.client.model;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.armor.WroughtHelmModel;
import com.bobmowzie.mowziesmobs.client.render.block.GongRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.Identifier;

public class LayerHandler {
    public static final ModelLayerLocation WROUGHT_HELM_LAYER = register("wrought_helm", "main");
    public static final ModelLayerLocation GONG_LAYER = register("gong", "main");

    public static void registerLayers() {
        ModelLayerRegistry.registerModelLayer(WROUGHT_HELM_LAYER, WroughtHelmModel::createArmorLayer);
        ModelLayerRegistry.registerModelLayer(GONG_LAYER, GongRenderer::createBodyLayer);
    }

    private static ModelLayerLocation register(String model, String layer) {
        return new ModelLayerLocation(Identifier.fromNamespaceAndPath(MMCommon.MODID, model), layer);
    }
}
