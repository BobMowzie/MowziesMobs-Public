package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.entity.ModelSculptor;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.GeckoSunblockLayer;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.ItemLayerSculptorStaff;
import com.bobmowzie.mowziesmobs.server.entity.sculptor.EntitySculptor;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.util.ARGB;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.Identifier;

import java.util.Optional;

public class RenderSculptor extends MowzieGeoEntityRenderer<EntitySculptor> {
    public final Identifier staff_geo_location = Identifier.fromNamespaceAndPath(MMCommon.MODID, "geo/sculptor_staff.geo.json");
    public final Identifier staff_tex_location = Identifier.fromNamespaceAndPath(MMCommon.MODID, "textures/item/sculptor_staff.png");

    public RenderSculptor(EntityRendererProvider.Context renderManager) {
        super(renderManager, new ModelSculptor());
        this.withRenderLayer(new FrozenRenderHandler.GeckoLayerFrozen<>(this, renderManager));
        this.withRenderLayer(new GeckoSunblockLayer<>(this, renderManager));
        this.withRenderLayer(new ItemLayerSculptorStaff(this, "backItem"));
        this.withRenderLayer(new ItemLayerSculptorStaff(this,"itemHandLeft"));
        this.withRenderLayer(new ItemLayerSculptorStaff(this,"itemHandRight"));
        this.shadowRadius = 0.7f;

    }

    @Override
    public void renderUpdates(EntitySculptor entity, float partialTick) {
        super.renderUpdates(entity, partialTick);
        MowzieGeoModel<EntitySculptor> model = getMowzieGeoModel();
        Optional<MowzieGeoBone> frontCloth = model.getBone("clothFront");
        frontCloth.ifPresent(geoBone -> entity.frontClothRot = geoBone.getModelRotationMat());

        Optional<MowzieGeoBone> disappearControllerBone = model.getBone("disappearController");
        disappearControllerBone.ifPresent(geoBone -> entity.disappearController = geoBone.getPosX());

        Optional<MowzieGeoBone> calfRight = model.getBone("calfRight");
        Optional<MowzieGeoBone> calfLeft = model.getBone("calfLeft");
        Optional<MowzieGeoBone> thighRight = model.getBone("thighRight");
        Optional<MowzieGeoBone> thighLeft = model.getBone("thighLeft");
        Optional<MowzieGeoBone> skirtEndRight = model.getBone("skirtEndRight");
        Optional<MowzieGeoBone> skirtEndLeft = model.getBone("skirtEndLeft");
        Optional<MowzieGeoBone> skirtFrontLocRight = model.getBone("skirtFrontLocRight");
        Optional<MowzieGeoBone> skirtFrontLocLeft = model.getBone("skirtFrontLocLeft");
        Optional<MowzieGeoBone> skirtBackLocRight = model.getBone("skirtBackLocRight");
        Optional<MowzieGeoBone> skirtBackLocLeft = model.getBone("skirtBackLocLeft");
        calfRight.ifPresent(geoBone -> entity.calfRPos = geoBone.getModelPosition());
        calfLeft.ifPresent(geoBone -> entity.calfLPos = geoBone.getModelPosition());
        thighRight.ifPresent(geoBone -> entity.thighRPos = geoBone.getModelPosition());
        thighLeft.ifPresent(geoBone -> entity.thighLPos = geoBone.getModelPosition());
        skirtEndRight.ifPresent(geoBone -> entity.skirtEndRPos = geoBone.getModelPosition());
        skirtEndLeft.ifPresent(geoBone -> entity.skirtEndLPos = geoBone.getModelPosition());
        skirtFrontLocRight.ifPresent(geoBone -> entity.skirtLocFrontRPos = geoBone.getModelPosition());
        skirtFrontLocLeft.ifPresent(geoBone -> entity.skirtLocFrontLPos = geoBone.getModelPosition());
        skirtBackLocRight.ifPresent(geoBone -> entity.skirtLocBackRPos = geoBone.getModelPosition());
        skirtBackLocLeft.ifPresent(geoBone -> entity.skirtLocBackLPos = geoBone.getModelPosition());

        this.shadowRadius = 0.7f * (1.0f - entity.disappearController);
    }

    @Override
    public int getRenderColor(EntitySculptor animatable, Void relatedObject, float partialTick) {
        return ARGB.colorFromFloat(1.0f - animatable.disappearController, 1, 1, 1);
    }

    @Override
    public RenderType getRenderType(EntitySculptor animatable, Identifier texture) {
        if (animatable.disappearController > 0) {
            return RenderTypes.entityTranslucent(texture);
        }
        else {
            return super.getRenderType(animatable, texture);
        }
    }
}
