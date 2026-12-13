package com.bobmowzie.mowziesmobs.mixin;

import com.bobmowzie.mowziesmobs.platform.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBehaviour.Properties.class)
public abstract class BlockPropertiesMixin {
    // Copies run through the private constructor, so tagging the factory results covers of() and ofFullCopy() alike.
    @Inject(method = {"of", "ofFullCopy", "ofLegacyCopy"}, at = @At("RETURN"))
    private static void mowziesMobs$idFromRegister(CallbackInfoReturnable<BlockBehaviour.Properties> cir) {
        DeferredRegister.registeringKey(Registries.BLOCK).ifPresent(cir.getReturnValue()::setId);
    }
}
