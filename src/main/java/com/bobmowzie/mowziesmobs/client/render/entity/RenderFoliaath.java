package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelFoliaath;
import com.bobmowzie.mowziesmobs.server.entity.foliaath.EntityFoliaath;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

public class RenderFoliaath extends MowzieMobRenderer<EntityFoliaath, ModelFoliaath<EntityFoliaath>> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/entity/foliaath.png");

    public RenderFoliaath(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelFoliaath<>(), 0);
    }

    @Override
    protected float getFlipDegrees() {
        return 0;
    }

    @Override
    public Identifier getTextureLocation(EntityFoliaath entity) {
        return RenderFoliaath.TEXTURE;
    }

}
