package com.bobmowzie.mowziesmobs.client.render.item;

import com.bobmowzie.mowziesmobs.client.model.armor.UmvuthanaMaskModel;
import com.bobmowzie.mowziesmobs.server.entity.umvuthana.MaskType;
import com.bobmowzie.mowziesmobs.server.item.ItemUmvuthanaMask;
import com.geckolib.renderer.GeoItemRenderer;

public class RenderUmvuthanaMaskItem extends GeoItemRenderer<ItemUmvuthanaMask> {

    public RenderUmvuthanaMaskItem(MaskType type) {
        super(new UmvuthanaMaskModel(type));
    }
}
