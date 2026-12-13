package com.bobmowzie.mowziesmobs.mixin;

import com.bobmowzie.mowziesmobs.platform.event.BlockEvent;
import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    @WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BlockItem;placeBlock(Lnet/minecraft/world/item/context/BlockPlaceContext;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean mowziesMobs$onPlace(BlockItem item, BlockPlaceContext context, BlockState state, Operation<Boolean> original) {
        BlockEvent.EntityPlaceEvent event = new BlockEvent.EntityPlaceEvent(context.getLevel(), context.getClickedPos(), state, context.getPlayer());
        if (MMEvents.BLOCK_PLACE.post(event).isCanceled()) return false;
        return original.call(item, context, state);
    }
}
