package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class CriticalHitEvent extends PlayerEvent {
    public static final float VANILLA_MULTIPLIER = 1.5F;

    private final Entity target;
    private final boolean vanillaCritical;
    private boolean criticalHit;
    private float damageMultiplier = VANILLA_MULTIPLIER;

    public CriticalHitEvent(Player player, Entity target, boolean vanillaCritical) {
        super(player);
        this.target = target;
        this.vanillaCritical = vanillaCritical;
        this.criticalHit = vanillaCritical;
    }

    public Entity getTarget() {
        return target;
    }

    public boolean isVanillaCritical() {
        return vanillaCritical;
    }

    public boolean isCriticalHit() {
        return criticalHit;
    }

    public void setCriticalHit(boolean criticalHit) {
        this.criticalHit = criticalHit;
    }

    public float getDamageMultiplier() {
        return damageMultiplier;
    }

    public void setDamageMultiplier(float damageMultiplier) {
        this.damageMultiplier = damageMultiplier;
    }
}
