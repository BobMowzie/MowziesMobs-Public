package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelWroughtnaut;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.ItemLayer;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.WroughtnautEyesLayer;
import com.bobmowzie.mowziesmobs.server.entity.wroughtnaut.EntityWroughtnaut;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.Items;

public class RenderWroughtnaut extends MowzieMobRenderer<EntityWroughtnaut, ModelWroughtnaut<EntityWroughtnaut>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/wroughtnaut.png");

    public RenderWroughtnaut(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelWroughtnaut<>(), 1.0F);
        addLayer(new WroughtnautEyesLayer<>(this));
        addLayer(new ItemLayer<>(this, getModel().sword, Items.DIAMOND_SWORD.getDefaultInstance(), ItemDisplayContext.GROUND));
    }
    

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EntityWroughtnaut entity) {
        return RenderWroughtnaut.TEXTURE;
    }
}
