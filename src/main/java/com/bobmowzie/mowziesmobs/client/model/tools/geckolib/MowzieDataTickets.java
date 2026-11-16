package com.bobmowzie.mowziesmobs.client.model.tools.geckolib;

import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.constant.dataticket.DataTicket;
import net.minecraft.world.entity.Entity;

public final class MowzieDataTickets {
    // shortcut: models read the live entity during the render pass instead of copied render-state fields. Fine while extract and submit share the render thread; split per field if GeckoLib ever renders off-thread.
    public static final DataTicket<GeoAnimatable> ANIMATABLE = DataTicket.create("mowziesmobs_animatable", GeoAnimatable.class);
    public static final DataTicket<Entity> ENTITY = DataTicket.create("mowziesmobs_entity", Entity.class);
    public static final DataTicket<EntityModelData> ENTITY_MODEL_DATA = DataTicket.create("mowziesmobs_entity_model_data", EntityModelData.class);
    public static final DataTicket<Float> LIMB_SWING = DataTicket.create("mowziesmobs_limb_swing", Float.class);
    public static final DataTicket<Float> LIMB_SWING_AMOUNT = DataTicket.create("mowziesmobs_limb_swing_amount", Float.class);

    private MowzieDataTickets() {
    }
}
