package com.bobmowzie.mowziesmobs.client.model.entity;

import net.minecraft.client.renderer.rendertype.RenderTypes;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityRockSling;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Blocks;
import com.geckolib.model.GeoModel;

import java.util.Map;
import java.util.TreeMap;

public class ModelRockSling extends GeoModel<EntityRockSling> {
    static Map<String, Identifier> texMap;
    private static final Identifier TEXTURE_DIRT = Identifier.withDefaultNamespace("textures/block/dirt.png");
    private static final Identifier TEXTURE_STONE = Identifier.withDefaultNamespace("textures/block/stone.png");
    private static final Identifier TEXTURE_SANDSTONE = Identifier.withDefaultNamespace("textures/block/sandstone.png");
    private static final Identifier TEXTURE_CLAY = Identifier.withDefaultNamespace("textures/block/clay.png");

    public ModelRockSling(){
        super();
        texMap = new TreeMap<>();
        texMap.put(Blocks.STONE.getDescriptionId(), TEXTURE_STONE);
        texMap.put(Blocks.DIRT.getDescriptionId(), TEXTURE_DIRT);
        texMap.put(Blocks.CLAY.getDescriptionId(), TEXTURE_CLAY);
        texMap.put(Blocks.SANDSTONE.getDescriptionId(), TEXTURE_SANDSTONE);
    }

    @Override
    public Identifier getAnimationResource(EntityRockSling entity) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "animations/rock_sling.animation.json");
    }

    @Override
    public Identifier getModelResource(EntityRockSling entity) {
        return Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/rock_sling.geo.json");

    }

    @Override
    public Identifier getTextureResource(EntityRockSling entity) {
        if (entity.storedBlock != null) {
            Identifier tex = texMap.get(entity.storedBlock.getBlock().getDescriptionId());
            if (tex != null) return tex;
        }
        return TEXTURE_DIRT;
    }

    @Override
    public RenderType getRenderType(EntityRockSling animatable, Identifier texture) {
        return RenderTypes.entityCutoutCull(texture);
    }
}
