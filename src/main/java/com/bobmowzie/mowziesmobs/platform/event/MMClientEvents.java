package com.bobmowzie.mowziesmobs.platform.event;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class MMClientEvents {
    public static final EventBus<LevelTickEvent.Post> LEVEL_TICK = new EventBus<>();
    public static final EventBus<InputEvent.InteractionKeyMappingTriggered> INTERACTION_KEY = new EventBus<>();
    public static final EventBus<ComputeFovModifierEvent> COMPUTE_FOV_MODIFIER = new EventBus<>();
    public static final EventBus<RenderFrameEvent.Pre> RENDER_FRAME_PRE = new EventBus<>();
    public static final EventBus<ViewportEvent.ComputeCameraAngles> COMPUTE_CAMERA_ANGLES = new EventBus<>();
    public static final EventBus<RenderHandEvent> RENDER_HAND = new EventBus<>();
    public static final EventBus<RenderFrameEvent.Post> RENDER_FRAME_POST = new EventBus<>();
    public static final EventBus<CustomizeGuiOverlayEvent.BossEventProgress> BOSS_EVENT_PROGRESS = new EventBus<>();

    private MMClientEvents() {
    }

    public static void init() {
        ClientEntityEvents.ENTITY_LOAD.register((entity, level) -> MMEvents.ENTITY_JOIN_LEVEL.post(new EntityJoinLevelEvent(entity, level)));
        ClientTickEvents.END_LEVEL_TICK.register(level -> LEVEL_TICK.post(new LevelTickEvent.Post(level)));
    }
}
