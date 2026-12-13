package com.bobmowzie.mowziesmobs.platform.item;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** The NeoForge IItemExtension hooks upstream items override. */
public interface MMItemExtensions {
    /** Return true to cancel the attack. Fired from MMEvents' attack callback. */
    default boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity) {
        return false;
    }

    /** Return true to cancel the swing. Fired from LivingEntityMixin. */
    default boolean onEntitySwing(ItemStack stack, LivingEntity entity, InteractionHand hand) {
        return false;
    }
}
