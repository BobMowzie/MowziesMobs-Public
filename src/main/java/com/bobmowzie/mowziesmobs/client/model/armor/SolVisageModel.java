package com.bobmowzie.mowziesmobs.client.model.armor;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.render.entity.RenderUmvuthi;
import com.bobmowzie.mowziesmobs.server.item.ItemSolVisage;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.Identifier;
import software.bernie.geckolib.model.GeoModel;

public class SolVisageModel extends GeoModel<ItemSolVisage> {

	@Override
	public Identifier getModelResource(ItemSolVisage object) {
		return Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/sol_visage.geo.json");
	}

	@Override
	public Identifier getTextureResource(ItemSolVisage object) {
		return RenderUmvuthi.TEXTURE;
	}

	@Override
	public Identifier getAnimationResource(ItemSolVisage animatable) {
		return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/sol_visage.animation.json");
	}

	@Override
	public RenderType getRenderType(ItemSolVisage animatable, Identifier texture) {
		return RenderType.entityCutoutNoCull(texture);
	}
}