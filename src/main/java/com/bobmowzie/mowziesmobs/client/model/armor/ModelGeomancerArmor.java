package com.bobmowzie.mowziesmobs.client.model.armor;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.item.ItemGeomancerArmor;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;

/** Cloth posing lives in {@code RenderGeomancerArmor}: GeckoLib 5 models never see the wearer. */
public class ModelGeomancerArmor extends GeoModel<ItemGeomancerArmor> {
    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/geomancer_armor.geo.json");
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/item/geomancer_armor.png");
    }

    @Override
    public Identifier getAnimationResource(ItemGeomancerArmor animatable) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/empty.animation.json");
    }
}
