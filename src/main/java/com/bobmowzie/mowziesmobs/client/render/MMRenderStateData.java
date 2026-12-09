package com.bobmowzie.mowziesmobs.client.render;

import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;

/** Mowzie data copied onto every living entity's render state, for layers added to vanilla renderers. */
public final class MMRenderStateData {
    public static final RenderStateDataKey<Boolean> FROZEN = RenderStateDataKey.create(() -> "mowziesmobs:frozen");
    public static final RenderStateDataKey<Boolean> SUNBLOCK = RenderStateDataKey.create(() -> "mowziesmobs:sunblock");

    private MMRenderStateData() {
    }
}
