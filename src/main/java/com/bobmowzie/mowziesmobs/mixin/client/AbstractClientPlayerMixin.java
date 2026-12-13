package com.bobmowzie.mowziesmobs.mixin.client;

import com.bobmowzie.mowziesmobs.platform.event.ComputeFovModifierEvent;
import com.bobmowzie.mowziesmobs.platform.event.MMClientEvents;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.player.AbstractClientPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin {
    @ModifyReturnValue(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private float mowziesMobs$computeFovModifier(float original) {
        return MMClientEvents.COMPUTE_FOV_MODIFIER.post(new ComputeFovModifierEvent((AbstractClientPlayer) (Object) this, original)).getNewFovModifier();
    }
}
