package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.LerpingBossEvent;

public abstract class CustomizeGuiOverlayEvent extends Event {
    private final GuiGraphicsExtractor guiGraphics;

    protected CustomizeGuiOverlayEvent(GuiGraphicsExtractor guiGraphics) {
        this.guiGraphics = guiGraphics;
    }

    public GuiGraphicsExtractor getGuiGraphics() {
        return guiGraphics;
    }

    /** Posted per boss bar from {@code BossHealthOverlayMixin}. Cancel to skip vanilla's bar and name. */
    public static class BossEventProgress extends CustomizeGuiOverlayEvent {
        private final LerpingBossEvent bossEvent;
        private final int x;
        private final int y;
        private int increment;

        public BossEventProgress(GuiGraphicsExtractor guiGraphics, LerpingBossEvent bossEvent, int x, int y, int increment) {
            super(guiGraphics);
            this.bossEvent = bossEvent;
            this.x = x;
            this.y = y;
            this.increment = increment;
        }

        public LerpingBossEvent getBossEvent() {
            return bossEvent;
        }

        public int getX() {
            return x;
        }

        public int getY() {
            return y;
        }

        public int getIncrement() {
            return increment;
        }

        public void setIncrement(int increment) {
            this.increment = increment;
        }
    }
}
