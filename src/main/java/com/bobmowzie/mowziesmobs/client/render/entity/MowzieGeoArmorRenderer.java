package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieDataTickets;
import com.geckolib.animatable.GeoItem;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoArmorRenderer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.Item;

/**
 * GeckoLib 5 armour renderer that hands the wearer to the model and animation controllers.
 * shortcut: bones follow the vanilla part rotations only, so armour on a player mid-ability (animated player) does not follow
 * Mowzie's world-space part poses as upstream's {@code copyFrom} did. Place segment bones from {@code ModelPartMatrix.getWorldPose} if it looks off in game.
 */
public class MowzieGeoArmorRenderer<T extends Item & GeoItem> extends GeoArmorRenderer<T, HumanoidRenderState> {
    public MowzieGeoArmorRenderer(GeoModel<T> modelProvider) {
        super(modelProvider);
    }

    @Override
    public void captureDefaultRenderState(T animatable, RenderData renderData, HumanoidRenderState renderState, float partialTick) {
        super.captureDefaultRenderState(animatable, renderData, renderState, partialTick);
        if (renderData.entity() != null) renderState.addGeckolibData(MowzieDataTickets.ENTITY, renderData.entity());
    }
}
