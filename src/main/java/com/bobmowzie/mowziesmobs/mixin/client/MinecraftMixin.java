package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import com.bobmowzie.mowziesmobs.platform.event.PlayerInteractEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow public @Nullable LocalPlayer player;
    @Shadow public @Nullable HitResult hitResult;

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void mowziesMobs$onLeftClickEmpty(CallbackInfoReturnable<Boolean> cir) {
        if (player != null && mowziesMobs$aimingAtNothing()) {
            MMEvents.LEFT_CLICK_EMPTY.post(new PlayerInteractEvent.LeftClickEmpty(player));
        }
    }

    @Inject(method = "startUseItem", at = @At("HEAD"))
    private void mowziesMobs$onRightClickEmpty(CallbackInfo ci) {
        if (player != null && mowziesMobs$aimingAtNothing() && player.getMainHandItem().isEmpty()) {
            MMEvents.RIGHT_CLICK_EMPTY.post(new PlayerInteractEvent.RightClickEmpty(player, InteractionHand.MAIN_HAND));
        }
    }

    @org.spongepowered.asm.mixin.Unique
    private boolean mowziesMobs$aimingAtNothing() {
        return hitResult == null || hitResult.getType() == HitResult.Type.MISS;
    }
}
