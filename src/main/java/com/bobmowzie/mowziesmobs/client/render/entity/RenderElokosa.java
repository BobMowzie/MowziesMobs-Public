package com.bobmowzie.mowziesmobs.client.render.entity;

import com.bobmowzie.mowziesmobs.client.model.entity.ModelElokosa;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.ElokosaHandSymbolGeoLayer;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.ElokosaTransformGeoLayer;
import com.bobmowzie.mowziesmobs.server.entity.elokosa.EntityElokosa;
import com.bobmowzie.mowziesmobs.server.entity.umvuthana.EntityUmvuthana;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import com.bobmowzie.mowziesmobs.client.render.entity.layer.MowzieGlowingGeoLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;

public class RenderElokosa extends MowzieGeoEntityRenderer<EntityElokosa> {
    public RenderElokosa(EntityRendererProvider.Context mgr) {
        super(mgr, new ModelElokosa());
        withRenderLayer(new MowzieGlowingGeoLayer<>(this));
        withRenderLayer(new ElokosaTransformGeoLayer(this));
        withRenderLayer(new ElokosaHandSymbolGeoLayer(this));
        this.shadowRadius = 0.9f;
    }

    @Override
    public void renderUpdates(EntityElokosa entity, float partialTick) {
        super.renderUpdates(entity, partialTick);
        int index = 1;
        for (Vec3[] droolPos : entity.droolPositions) {
            if (droolPos != null && droolPos.length > 0) {
                MowzieGeoBone droolPosBone = getMowzieGeoModel().getMowzieBone("droolPos" + index);
                if (droolPosBone != null) {
                    Vector3d worldPos = droolPosBone.getWorldPosition();
                    droolPos[0] = new Vec3(worldPos.x, worldPos.y, worldPos.z);
                }
            }
            index++;
        }
    }

    @Override
    public boolean shouldRender(EntityElokosa entity, Frustum p_114492_, double p_114493_, double p_114494_, double p_114495_, float partialTick) {
        boolean result = super.shouldRender(entity, p_114492_, p_114493_, p_114494_, p_114495_, partialTick);
        if (!result) {
            int index = 0;
            float[] offsets = { 0.1f, 0, -0.13f, 0.04f, 0.082f, -0.023f, -0.068f };
            for (Vec3[] droolPos : entity.droolPositions) {
                if (droolPos != null && droolPos.length > 0) {
                    Vec3 centerPos = new Vec3(entity.getX(), entity.getY() + entity.getBbHeight()/2.0 , entity.getZ());
                    Vec3 headPos = centerPos.add(new Vec3(0.72, 0, 0).yRot((float) Math.toRadians(-entity.yBodyRot - 100)));
                    Vec3 offsetPos = headPos.add(new Vec3(0.13 + offsets[index % offsets.length], 0, 0).yRot(index * Mth.TWO_PI / (float) entity.droolPositions.size()));
                    droolPos[0] = offsetPos;
                }
                index++;
            }
        }
        return result;
    }

    @Override
    protected float getShadowRadius(LivingEntityRenderState renderState) {
        EntityElokosa entity = entityOf(renderState);
        float whichForm = 0;
        if (getMowzieGeoModel().isInitialized()) {
            whichForm = -getMowzieGeoModel().getControllerValue("whichFormController");
        }
        if (whichForm <= 0.1f) {
            if (entity.getNightForm()) {
                return 0.9f;
            }
            else {
                return 0.4f;
            }
        }
        return Mth.lerp(whichForm, 0.4f, 0.9f);
    }
}
