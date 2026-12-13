package com.bobmowzie.mowziesmobs.platform.event;

/** Base for the NeoForge event stand-ins. Every event is cancellable; non-cancellable ones just never check. */
public abstract class Event {
    private boolean canceled;

    public boolean isCanceled() {
        return canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
