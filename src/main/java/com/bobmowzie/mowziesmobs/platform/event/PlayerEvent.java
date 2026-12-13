package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.world.entity.player.Player;

public abstract class PlayerEvent extends Event {
    private final Player player;

    protected PlayerEvent(Player player) {
        this.player = player;
    }

    public Player getEntity() {
        return player;
    }

    public static class PlayerRespawnEvent extends PlayerEvent {
        public PlayerRespawnEvent(Player player) {
            super(player);
        }
    }
}
