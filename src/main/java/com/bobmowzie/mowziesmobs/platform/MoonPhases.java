package com.bobmowzie.mowziesmobs.platform;

import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;

/** {@code Level.getMoonPhase()}, gone in 26.x. Same indices: 0 full moon, 4 new moon. */
public final class MoonPhases {
    private MoonPhases() {
    }

    public static int of(Level level) {
        return level.environmentAttributes().getDimensionValue(EnvironmentAttributes.MOON_PHASE).index();
    }
}
