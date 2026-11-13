package com.bobmowzie.mowziesmobs.platform.event;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;

public final class MMClientEvents {
    private MMClientEvents() {
    }

    public static void init() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> MMEvents.ENTITY_JOIN_LEVEL.post(new EntityJoinLevelEvent(entity, level)));
    }
}
