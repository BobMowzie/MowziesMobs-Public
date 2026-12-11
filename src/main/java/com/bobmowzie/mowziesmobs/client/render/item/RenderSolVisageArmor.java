package com.bobmowzie.mowziesmobs.client.render.item;

import com.bobmowzie.mowziesmobs.client.model.armor.SolVisageModel;
import com.bobmowzie.mowziesmobs.client.render.entity.MowzieGeoArmorRenderer;
import com.bobmowzie.mowziesmobs.server.item.ItemSolVisage;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

public class RenderSolVisageArmor extends MowzieGeoArmorRenderer<ItemSolVisage> {

    public RenderSolVisageArmor() {
        super(new SolVisageModel());
    }

    @Override
    public RenderType getRenderType(HumanoidRenderState renderState, Identifier texture) {
        return RenderTypes.entityCutout(texture);
    }
}
