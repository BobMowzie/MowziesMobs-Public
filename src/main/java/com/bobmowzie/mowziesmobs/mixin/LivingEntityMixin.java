package com.bobmowzie.mowziesmobs.mixin;

import com.bobmowzie.mowziesmobs.platform.event.EntityTickEvent;
import com.bobmowzie.mowziesmobs.platform.event.LivingDamageEvent;
import com.bobmowzie.mowziesmobs.platform.event.LivingEntityUseItemEvent;
import com.bobmowzie.mowziesmobs.platform.event.LivingEvent;
import com.bobmowzie.mowziesmobs.platform.event.LivingFallEvent;
import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import com.bobmowzie.mowziesmobs.platform.event.MobEffectEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.bobmowzie.mowziesmobs.platform.item.MMItemExtensions;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Unique
    private LivingEntity mowziesMobs$self() {
        return (LivingEntity) (Object) this;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void mowziesMobs$onTick(CallbackInfo ci) {
        MMEvents.ENTITY_TICK.post(new EntityTickEvent.Post(mowziesMobs$self()));
    }

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$onSwing(InteractionHand hand, SwingAnimation animation, boolean sendToSwingingEntity, CallbackInfoReturnable<Boolean> cir) {
        ItemStack stack = mowziesMobs$self().getItemInHand(hand);
        if (stack.getItem() instanceof MMItemExtensions item && item.onEntitySwing(stack, mowziesMobs$self(), hand)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "jumpFromGround", at = @At("TAIL"))
    private void mowziesMobs$onJump(CallbackInfo ci) {
        MMEvents.JUMP.post(new LivingEvent.LivingJumpEvent(mowziesMobs$self()));
    }

    @WrapMethod(method = "causeFallDamage")
    private boolean mowziesMobs$onFall(double distance, float damageMultiplier, DamageSource source, Operation<Boolean> original) {
        LivingFallEvent event = MMEvents.FALL.post(new LivingFallEvent(mowziesMobs$self(), distance, damageMultiplier));
        if (event.isCanceled()) return false;
        return original.call(event.getDistance(), event.getDamageMultiplier(), source);
    }

    @Inject(method = "canBeAffected", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$onEffectApplicable(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        MobEffectEvent.Applicable event = MMEvents.EFFECT_APPLICABLE.post(new MobEffectEvent.Applicable(mowziesMobs$self(), effect));
        switch (event.getResult()) {
            case APPLY -> cir.setReturnValue(true);
            case DO_NOT_APPLY -> cir.setReturnValue(false);
            case DEFAULT -> { }
        }
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"))
    private void mowziesMobs$onEffectAdded(MobEffectInstance effect, @Nullable Entity source, CallbackInfoReturnable<Boolean> cir) {
        if (mowziesMobs$self().canBeAffected(effect)) {
            MMEvents.EFFECT_ADDED.post(new MobEffectEvent.Added(mowziesMobs$self(), effect));
        }
    }

    @Inject(method = "onEffectsRemoved", at = @At("HEAD"))
    private void mowziesMobs$onEffectsRemoved(Collection<MobEffectInstance> effects, CallbackInfo ci) {
        for (MobEffectInstance effect : effects) {
            MMEvents.EFFECT_REMOVE.post(new MobEffectEvent.Remove(mowziesMobs$self(), effect));
        }
    }

    @ModifyReturnValue(method = "getDamageAfterMagicAbsorb", at = @At("RETURN"))
    private float mowziesMobs$onDamagePre(float damage, DamageSource source) {
        return MMEvents.DAMAGE_PRE.post(new LivingDamageEvent.Pre(mowziesMobs$self(), source, damage)).getNewDamage();
    }

    @Inject(method = "startUsingItem", at = @At("HEAD"), cancellable = true)
    private void mowziesMobs$onStartUsingItem(InteractionHand hand, CallbackInfo ci) {
        LivingEntity self = mowziesMobs$self();
        if (MMEvents.USE_ITEM_START.post(new LivingEntityUseItemEvent.Start(self, self.getItemInHand(hand))).isCanceled()) {
            ci.cancel();
        }
    }
}
