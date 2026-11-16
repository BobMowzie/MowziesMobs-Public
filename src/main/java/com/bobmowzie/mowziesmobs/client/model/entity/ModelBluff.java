package com.bobmowzie.mowziesmobs.client.model.entity;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoBone;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieGeoModel;
import com.bobmowzie.mowziesmobs.server.entity.bluff.EntityBluff;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieAnimationState;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieDataTickets;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.EntityModelData;

public class ModelBluff extends MowzieGeoModel<EntityBluff> {
    public ModelBluff() {
        super();
    }

    @Override
    public Identifier getModelResource(EntityBluff object) {
        return MMCommon.resource("geo/bluff.geo.json");
    }

    @Override
    public Identifier getTextureResource(EntityBluff object) {
        return MMCommon.resource("textures/entity/bluff.png");
    }

    @Override
    public Identifier getAnimationResource(EntityBluff object) {
        return MMCommon.resource("animations/bluff.animation.json");
    }


    @Override
    public void setCustomAnimations(EntityBluff entity, long instanceId, MowzieAnimationState<EntityBluff> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        float frame = entity.frame + animationState.renderState().getPartialTick();
        float ticks = entity.tickCount;

        MowzieGeoBone rotation1 = getMowzieBone("rotation1");
        MowzieGeoBone rotation2 = getMowzieBone("rotation2");
        MowzieGeoBone rotation3 = getMowzieBone("rotation3");
        MowzieGeoBone core = getMowzieBone("core");

        if (entity.isAlive()) {
            rotation1.addRotY((frame % 360 / 4f));
            rotation2.addRotY((frame % 360 / 4f));
            rotation3.addRotY((frame % 360 / 4f));
            core.addRotY((frame % 360 / -4f));
            core.addPosY((float) (Math.sin(frame / 5f) *0.8f));
            core.addRotX((float) (Math.sin(frame / 9f) *1f));
        }

        MowzieGeoBone head = getMowzieBone("head");
        MowzieGeoBone root = getMowzieBone("root");

        EntityModelData data = animationState.getData(MowzieDataTickets.ENTITY_MODEL_DATA);
        float headYaw = Mth.wrapDegrees(data.netHeadYaw());
        float headPitch = Mth.wrapDegrees(data.headPitch());
        head.addRotX(headPitch * (float) Math.PI / 180F);
        root.addRotY(headYaw * (float) Math.PI / 180F);
    }
}