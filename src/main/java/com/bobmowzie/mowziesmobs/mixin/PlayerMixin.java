package com.bobmowzie.mowziesmobs.mixin;

import com.bobmowzie.mowziesmobs.platform.event.CriticalHitEvent;
import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import com.bobmowzie.mowziesmobs.platform.event.PlayerTickEvent;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class PlayerMixin {
    @Unique
    private float mowziesMobs$critMultiplier = CriticalHitEvent.VANILLA_MULTIPLIER;

    @Inject(method = "tick", at = @At("TAIL"))
    private void mowziesMobs$onTick(CallbackInfo ci) {
        MMEvents.PLAYER_TICK.post(new PlayerTickEvent.Post((Player) (Object) this));
    }

    // Vanilla only asks canCriticalAttack on a fully charged swing, which upstream's listener also requires.
    @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;canCriticalAttack(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean mowziesMobs$onCriticalHit(Player player, Entity target, Operation<Boolean> original) {
        CriticalHitEvent event = MMEvents.CRITICAL_HIT.post(new CriticalHitEvent(player, target, original.call(player, target)));
        mowziesMobs$critMultiplier = event.getDamageMultiplier();
        return event.isCriticalHit();
    }

    @ModifyConstant(method = "attack", constant = @Constant(floatValue = CriticalHitEvent.VANILLA_MULTIPLIER))
    private float mowziesMobs$critMultiplier(float vanilla) {
        float multiplier = mowziesMobs$critMultiplier;
        mowziesMobs$critMultiplier = CriticalHitEvent.VANILLA_MULTIPLIER;
        return multiplier;
    }
}
