package com.bobmowzie.mowziesmobs.client.render.item;

import com.bobmowzie.mowziesmobs.client.model.item.ModelEarthrendGauntlet;
import com.bobmowzie.mowziesmobs.server.item.ItemEarthrendGauntlet;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.GeoItemRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.world.item.ItemDisplayContext;

public class RenderEarthrendGauntlet extends GeoItemRenderer<ItemEarthrendGauntlet> {

    public RenderEarthrendGauntlet() {
        super(new ModelEarthrendGauntlet());
    }

    @Override
    public void adjustModelBonesForRender(RenderPassInfo<GeoRenderState> renderPassInfo, BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        ItemDisplayContext transformType = renderPassInfo.getGeckolibData(DataTickets.ITEM_RENDER_PERSPECTIVE);
        boolean leftHand = transformType == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || transformType == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        snapshots.ifPresent("root", bone -> bone.skipRender(leftHand).skipChildrenRender(leftHand));
        snapshots.ifPresent("rootFlipped", bone -> bone.skipRender(!leftHand).skipChildrenRender(!leftHand));
    }
}
