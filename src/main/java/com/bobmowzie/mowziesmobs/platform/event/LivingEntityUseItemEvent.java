package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public abstract class LivingEntityUseItemEvent extends LivingEvent {
    private final ItemStack item;

    protected LivingEntityUseItemEvent(LivingEntity entity, ItemStack item) {
        super(entity);
        this.item = item;
    }

    public ItemStack getItem() {
        return item;
    }

    public static class Start extends LivingEntityUseItemEvent {
        public Start(LivingEntity entity, ItemStack item) {
            super(entity, item);
        }
    }
}
