package com.bobmowzie.mowziesmobs.client.render.item;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.client.model.armor.SolVisageModel;
import com.bobmowzie.mowziesmobs.server.item.ItemSolVisage;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import com.geckolib.renderer.GeoItemRenderer;

public class RenderSolVisageItem extends GeoItemRenderer<ItemSolVisage> {

    public RenderSolVisageItem() {
        super(new SolVisageModel());
    }

    @Override
    public RenderType getRenderType(ItemSolVisage animatable, Identifier texture, @Nullable MultiBufferSource bufferSource, float partialTick) {
        return RenderTypes.armorCutoutNoCull(texture);
    }
}
