package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.client.KeyMapping;

public abstract class InputEvent extends Event {
    /** Posted when attack or use is triggered, before vanilla handles it. */
    public static class InteractionKeyMappingTriggered extends InputEvent {
        private final KeyMapping keyMapping;

        public InteractionKeyMappingTriggered(KeyMapping keyMapping) {
            this.keyMapping = keyMapping;
        }

        public KeyMapping getKeyMapping() {
            return keyMapping;
        }
    }
}
