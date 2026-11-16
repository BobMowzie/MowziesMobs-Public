package com.bobmowzie.mowziesmobs.server.entity;

import net.minecraft.server.level.ServerLevel;
import com.bobmowzie.mowziesmobs.client.model.tools.dynamics.GeckoDynamicChain;
import com.bobmowzie.mowziesmobs.client.model.tools.geckolib.MowzieAnimationController;
import com.bobmowzie.mowziesmobs.server.ability.Ability;
import com.bobmowzie.mowziesmobs.server.ability.AbilityHandler;
import com.bobmowzie.mowziesmobs.server.ability.AbilityType;
import com.bobmowzie.mowziesmobs.server.ability.abilities.player.SimpleAnimationAbility;
import com.bobmowzie.mowziesmobs.server.capability.AbilityData;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.object.PlayState;
import com.geckolib.animation.RawAnimation;
import com.geckolib.util.GeckoLibUtil;

public abstract class MowzieGeckoEntity extends MowzieEntity implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected MowzieAnimationController<MowzieGeckoEntity> controller = new MowzieAnimationController<>("controller", 5, this::predicate, 0);

    public GeckoDynamicChain[] dynamicChains;

    public double moveDirForward;
    public double moveDirBackward;
    public double moveDirLeft;
    public double moveDirRight;
    public double prevMoveDirForward;
    public double prevMoveDirBackward;
    public double prevMoveDirLeft;
    public double prevMoveDirRight;

    public float lastRenderUpdateTime;

    public MowzieGeckoEntity(EntityType<? extends MowzieEntity> type, Level world) {
        super(type, world);
    }

    @Override
    protected int getDeathDuration() {
        Ability<?>deathAbility = getActiveAbility();
        if (deathAbility instanceof SimpleAnimationAbility) return ((SimpleAnimationAbility) deathAbility).getDuration();
        return 20;
    }

    @Override
    public void writeSpawnData(@NotNull RegistryFriendlyByteBuf buffer) {

    }

    public abstract AbilityType getHurtAbility();

    public abstract AbilityType getDeathAbility();

    public boolean shouldPlayHurtAnimation(DamageSource source, float damage) {
        return playsHurtAnimation;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        boolean attack = super.hurtServer(level, source, damage);
        if (attack) {
            if (getHealth() > 0.0F && (getActiveAbility() == null || (getActiveAbility().damageInterrupts() && damage >= getActiveAbility().damageInterruptThreshold())) && shouldPlayHurtAnimation(source, damage)) {
                sendAbilityMessage(getHurtAbility());
            } else if (getHealth() <= 0.0F) {
                sendAbilityMessage(getDeathAbility());
            }
        }
        return attack;
    }

    @Override
    public void tick() {
        super.tick();

        if (doDirectionalWalk()) {
            prevMoveDirForward = moveDirForward;
            prevMoveDirBackward = moveDirBackward;
            prevMoveDirLeft = moveDirLeft;
            prevMoveDirRight = moveDirRight;
            Vec3 moveVec = getDeltaMovement().yRot((float) Math.toRadians(yBodyRot + 90.0f)).multiply(1, 0, 1);
            if (moveVec.lengthSqr() > 0.01f * 0.01f) {
                moveVec = moveVec.normalize();
                moveDirForward = Math.max(0d, new Vec3(1.0, 0, 0).dot(moveVec));
                moveDirBackward = Math.max(0d, new Vec3(-1.0, 0, 0).dot(moveVec));
                moveDirLeft = Math.max(0d, new Vec3(0, 0, -1.0).dot(moveVec));
                moveDirRight = Math.max(0d, new Vec3(0, 0, 1.0).dot(moveVec));
            }
        }
    }

    protected boolean doDirectionalWalk() {
        return false;
    }

    protected <E extends GeoEntity> PlayState predicate(AnimationTest<E> state) {
        AbilityData abilityData = getAbilityData();

        if (abilityData == null) {
            return PlayState.STOP;
        }

        if (DataHandler.getData(this, DataHandler.FROZEN_DATA).getFrozen()) {
            return PlayState.STOP;
        }

        if (abilityData.getActiveAbility() != null) {
            getController().setTransitionTicks(0);
            return abilityData.animationPredicate(state, null);
        }
        else {
            loopingAnimations(state);
            return PlayState.CONTINUE;
        }
    }

    private static RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");

    protected <E extends GeoEntity> void loopingAnimations(AnimationTest<E> event) {
        event.controller().setAnimation(IDLE_ANIM);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(controller);
    }

    public MowzieAnimationController<MowzieGeckoEntity> getController() {
        return controller;
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    public AbilityType<?, ?>[] getAbilities() {
        return new AbilityType[]{};
    }

    public AbilityData getAbilityData() {
        return DataHandler.getData(this, DataHandler.ABILITY_DATA);
    }

    public Ability<?>getActiveAbility() {
        AbilityData data = getAbilityData();
        if (data == null) return null;
        return getAbilityData().getActiveAbility();
    }

    public AbilityType getActiveAbilityType() {
        Ability<?>ability = getActiveAbility();
        if (ability == null) return null;
        return ability.getAbilityType();
    }

    public Ability<?>getAbility(AbilityType abilityType) {
        AbilityData data = getAbilityData();
        if (data == null) return null;
        return getAbilityData().getAbilityMap().get(abilityType);
    }

    public void sendAbilityMessage(AbilityType abilityType) {
        AbilityHandler.INSTANCE.sendAbilityMessage(this, abilityType);
    }
}
