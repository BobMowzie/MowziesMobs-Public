package com.bobmowzie.mowziesmobs.client.model.armor;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.entity.umvuthana.MaskType;
import com.bobmowzie.mowziesmobs.server.item.ItemUmvuthanaMask;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;

/** One per mask type: GeckoLib 5 models only see the render state, not the item. */
public class UmvuthanaMaskModel extends GeoModel<ItemUmvuthanaMask> {
    private final Identifier model;
    private final Identifier texture;

    public UmvuthanaMaskModel(MaskType type) {
        this.model = Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/mask_" + type.name + ".geo.json");
        this.texture = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/item/umvuthana_mask_" + type.name + ".png");
    }

    @Override
    public Identifier getModelResource(GeoRenderState renderState) {
        return model;
    }

    @Override
    public Identifier getTextureResource(GeoRenderState renderState) {
        return texture;
    }

    @Override
    public Identifier getAnimationResource(ItemUmvuthanaMask animatable) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/umvuthana_mask.animation.json");
    }
}
