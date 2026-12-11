package com.bobmowzie.mowziesmobs.client.render.item;

import com.bobmowzie.mowziesmobs.client.model.item.ModelSculptorStaff;
import com.bobmowzie.mowziesmobs.server.item.ItemSculptorStaff;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;

public class RenderSculptorStaff extends GeoItemRenderer<ItemSculptorStaff> {
    // Read from the animated bone after posing, so colour and render type lag one frame, as upstream.
    public float disappearController = 0;

    public RenderSculptorStaff() {
        super(new ModelSculptorStaff());
    }

    @Override
    public int getRenderColor(ItemSculptorStaff animatable, RenderData renderData, float partialTick) {
        return ARGB.colorFromFloat(1.0f - disappearController, 1, 1, 1);
    }

    @Override
    public RenderType getRenderType(GeoRenderState renderState, Identifier texture) {
        if (disappearController > 0) {
            return RenderTypes.entityTranslucent(texture);
        }
        return super.getRenderType(renderState, texture);
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        snapshots.ifPresent("disappearController", bone -> disappearController = bone.getTranslateX());
    }
}
