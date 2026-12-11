package com.bobmowzie.mowziesmobs.client.model.armor;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.render.entity.RenderUmvuthi;
import com.bobmowzie.mowziesmobs.server.item.ItemSolVisage;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;

public class SolVisageModel extends GeoModel<ItemSolVisage> {

	@Override
	public Identifier getModelResource(GeoRenderState renderState) {
		return Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/sol_visage.geo.json");
	}

	@Override
	public Identifier getTextureResource(GeoRenderState renderState) {
		return RenderUmvuthi.TEXTURE;
	}

	@Override
	public Identifier getAnimationResource(ItemSolVisage animatable) {
		return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/sol_visage.animation.json");
	}
}
