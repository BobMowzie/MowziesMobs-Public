package com.bobmowzie.mowziesmobs.client.model.item;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.item.ItemEarthrendGauntlet;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class ModelEarthrendGauntlet extends GeoModel<ItemEarthrendGauntlet> {
    public static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/item/earthrend_gauntlet.png");

    @Override
    public Identifier getModelResource(ItemEarthrendGauntlet object) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/earthrend_gauntlet.geo.json");
    }

    @Override
    public Identifier getTextureResource(ItemEarthrendGauntlet object) {
        return TEXTURE;
    }

    @Override
    public Identifier getAnimationResource(ItemEarthrendGauntlet animatable) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/earthrend_gauntlet.animation.json");
    }
}