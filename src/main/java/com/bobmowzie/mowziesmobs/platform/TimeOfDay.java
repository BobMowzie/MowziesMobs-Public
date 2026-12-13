package com.bobmowzie.mowziesmobs.platform;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/** {@code Level.getTimeOfDay(0)}, gone in 26.x. Same curve: 0 at noon, 0.5 at midnight. */
public final class TimeOfDay {
    private TimeOfDay() {
    }

    public static float of(Level level) {
        double d = Mth.frac(level.getDefaultClockTime() / 24000.0 - 0.25);
        double e = 0.5 - Math.cos(d * Math.PI) / 2.0;
        return (float) (d * 2.0 + e) / 3.0F;
    }
}
