package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public abstract class PlayerInteractEvent extends PlayerEvent {
    private final InteractionHand hand;
    private final BlockPos pos;

    protected PlayerInteractEvent(Player player, InteractionHand hand, BlockPos pos) {
        super(player);
        this.hand = hand;
        this.pos = pos;
    }

    public InteractionHand getHand() {
        return hand;
    }

    public ItemStack getItemStack() {
        return getEntity().getItemInHand(hand);
    }

    public BlockPos getPos() {
        return pos;
    }

    public Level getLevel() {
        return getEntity().level();
    }

    /** Client only. */
    public static class RightClickEmpty extends PlayerInteractEvent {
        public RightClickEmpty(Player player, InteractionHand hand) {
            super(player, hand, player.blockPosition());
        }
    }

    public static class RightClickBlock extends PlayerInteractEvent {
        private final BlockHitResult hitVec;

        public RightClickBlock(Player player, InteractionHand hand, BlockHitResult hitVec) {
            super(player, hand, hitVec.getBlockPos());
            this.hitVec = hitVec;
        }

        public BlockHitResult getHitVec() {
            return hitVec;
        }

        public @Nullable Direction getFace() {
            return hitVec.getDirection();
        }
    }

    public static class RightClickItem extends PlayerInteractEvent {
        public RightClickItem(Player player, InteractionHand hand) {
            super(player, hand, player.blockPosition());
        }
    }

    public static class EntityInteract extends PlayerInteractEvent {
        private final Entity target;

        public EntityInteract(Player player, InteractionHand hand, Entity target) {
            super(player, hand, target.blockPosition());
            this.target = target;
        }

        public Entity getTarget() {
            return target;
        }
    }

    /** Client only. */
    public static class LeftClickEmpty extends PlayerInteractEvent {
        public LeftClickEmpty(Player player) {
            super(player, InteractionHand.MAIN_HAND, player.blockPosition());
        }
    }

    public static class LeftClickBlock extends PlayerInteractEvent {
        private final Direction face;

        public LeftClickBlock(Player player, InteractionHand hand, BlockPos pos, Direction face) {
            super(player, hand, pos);
            this.face = face;
        }

        public Direction getFace() {
            return face;
        }
    }
}
