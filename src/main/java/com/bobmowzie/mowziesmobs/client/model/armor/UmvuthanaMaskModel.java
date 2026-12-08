package com.bobmowzie.mowziesmobs.client.model.armor;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.item.ItemUmvuthanaMask;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import com.geckolib.model.GeoModel;

public class UmvuthanaMaskModel extends GeoModel<ItemUmvuthanaMask> {

    @Override
    public Identifier getModelResource(ItemUmvuthanaMask object) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/mask_" + object.getMaskType().name + ".geo.json");
    }

    @Override
    public Identifier getTextureResource(ItemUmvuthanaMask object) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/item/umvuthana_mask_" + object.getMaskType().name + ".png");
    }

    @Override
    public Identifier getAnimationResource(ItemUmvuthanaMask animatable) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/umvuthana_mask.animation.json");
    }

    @Override
    public RenderType getRenderType(ItemUmvuthanaMask animatable, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }
}