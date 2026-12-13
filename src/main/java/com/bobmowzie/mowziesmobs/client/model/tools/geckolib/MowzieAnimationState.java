package com.bobmowzie.mowziesmobs.client.model.tools.geckolib;

import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.base.GeoRenderState;

/** What GeckoLib 4 handed to {@code setCustomAnimations}, rebuilt from a GeckoLib 5 render state. */
public record MowzieAnimationState<T>(T animatable, GeoRenderState renderState) {
    public <D> D getData(DataTicket<D> ticket) {
        return renderState.getGeckolibData(ticket);
    }

    public float getPartialTick() {
        return renderState.getPartialTick();
    }

    public float getLimbSwing() {
        return renderState.getOrDefaultGeckolibData(MowzieDataTickets.LIMB_SWING, 0f);
    }

    public float getLimbSwingAmount() {
        return renderState.getOrDefaultGeckolibData(MowzieDataTickets.LIMB_SWING_AMOUNT, 0f);
    }
}
