package com.bobmowzie.mowziesmobs.mixin;

import com.bobmowzie.mowziesmobs.platform.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Item.Properties.class)
public abstract class ItemPropertiesMixin {
    @Inject(method = "<init>", at = @At("RETURN"))
    private void mowziesMobs$idFromRegister(CallbackInfo ci) {
        DeferredRegister.registeringKey(Registries.ITEM).ifPresent(((Item.Properties) (Object) this)::setId);
    }
}
