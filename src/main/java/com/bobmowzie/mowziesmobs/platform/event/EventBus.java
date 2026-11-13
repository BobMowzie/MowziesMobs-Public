package com.bobmowzie.mowziesmobs.platform.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/** Listeners after a cancel are skipped, like NeoForge's default receiveCanceled = false. */
public final class EventBus<E extends Event> {
    private final List<Consumer<E>> listeners = new CopyOnWriteArrayList<>();

    public void register(Consumer<E> listener) {
        listeners.add(listener);
    }

    public E post(E event) {
        for (Consumer<E> listener : listeners) {
            if (event.isCanceled()) break;
            listener.accept(event);
        }
        return event;
    }
}
