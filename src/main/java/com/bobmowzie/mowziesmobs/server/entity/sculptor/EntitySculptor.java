package com.bobmowzie.mowziesmobs.server.entity.sculptor;

import com.bobmowzie.mowziesmobs.platform.MMDataSerializers;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import com.geckolib.animation.object.LoopType;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.client.model.tools.dynamics.GeckoDynamicChain;
import com.bobmowzie.mowziesmobs.client.particle.ParticleHandler;
import com.bobmowzie.mowziesmobs.client.particle.util.AdvancedParticleBase;
import com.bobmowzie.mowziesmobs.client.particle.util.ParticleComponent;
import com.bobmowzie.mowziesmobs.client.particle.util.ParticleRotation;
import com.bobmowzie.mowziesmobs.client.sound.BossMusic;
import com.bobmowzie.mowziesmobs.client.sound.BossMusicPlayer;
import com.bobmowzie.mowziesmobs.server.ability.Ability;
import com.bobmowzie.mowziesmobs.server.ability.AbilityHandler;
import com.bobmowzie.mowziesmobs.server.ability.AbilitySection;
import com.bobmowzie.mowziesmobs.server.ability.AbilityType;
import com.bobmowzie.mowziesmobs.server.ability.abilities.mob.HurtAbility;
import com.bobmowzie.mowziesmobs.server.ability.abilities.player.SimpleAnimationAbility;
import com.bobmowzie.mowziesmobs.server.advancement.AdvancementHandler;
import com.bobmowzie.mowziesmobs.server.ai.UseAbilityAI;
import com.bobmowzie.mowziesmobs.server.bossinfo.BossInfoSculptor;
import com.bobmowzie.mowziesmobs.server.bossinfo.MMBossInfoServer;
import com.bobmowzie.mowziesmobs.server.capability.DataHandler;
import com.bobmowzie.mowziesmobs.server.capability.PlayerData;
import com.bobmowzie.mowziesmobs.server.config.ConfigHandler;
import com.bobmowzie.mowziesmobs.server.entity.EntityHandler;
import com.bobmowzie.mowziesmobs.server.entity.MowzieEntity;
import com.bobmowzie.mowziesmobs.server.entity.MowzieGeckoEntity;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityBoulderProjectile;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityBoulderSculptor;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityGeomancyBase;
import com.bobmowzie.mowziesmobs.server.entity.effects.geomancy.EntityPillar;
import com.bobmowzie.mowziesmobs.server.inventory.ContainerSculptorTrade;
import com.bobmowzie.mowziesmobs.server.item.ItemHandler;
import com.bobmowzie.mowziesmobs.server.item.ItemSculptorStaff;
import com.bobmowzie.mowziesmobs.server.loot.LootTableHandler;
import com.bobmowzie.mowziesmobs.server.potion.EffectGeomancy;
import com.bobmowzie.mowziesmobs.server.sound.MMSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.*;
import net.minecraft.world.scores.Team;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.GeoItem;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.cache.animation.Animation;
import com.geckolib.animation.state.AnimationTest;
import com.geckolib.animation.RawAnimation;

import org.jetbrains.annotations.Nullable;
import java.util.*;
import java.util.function.Predicate;

public class EntitySculptor extends MowzieGeckoEntity {
    public static int TEST_HEIGHT = 60;
    public static int TEST_RADIUS_BOTTOM = 6;
    public static int TEST_RADIUS = 12;
    public static int TEST_MAX_RADIUS_HEIGHT = 20;
    public static double TEST_RADIUS_FALLOFF = 5;
    private static final int HEAL_PAUSE = 75;

    public static float DEFENSE_HEALTH_THRESHOLD = 0.80f;

    // Data for the model to use for rigging
    public Vector3d calfRPos;
    public Vector3d calfLPos;
    public Vector3d thighRPos;
    public Vector3d thighLPos;
    public Vector3d skirtEndRPos;
    public Vector3d skirtEndLPos;
    public Vector3d skirtLocFrontRPos;
    public Vector3d skirtLocFrontLPos;
    public Vector3d skirtLocBackRPos;
    public Vector3d skirtLocBackLPos;
    public float disappearController = 0;
    public Matrix4f frontClothRot;

    public static final AbilityType<EntitySculptor, HurtAbility<EntitySculptor>> HURT_ABILITY = new AbilityType<>("sculptor_hurt", (type, entity) -> new HurtAbility<>(type, entity,RawAnimation.begin().thenPlay("hurt"), 16, 0));
    public static final AbilityType<EntitySculptor, SculptorDieAbility> DIE_ABILITY = new AbilityType<>("sculptor_die", SculptorDieAbility::new);
    public static final AbilityType<EntitySculptor, StartTestAbility> START_TEST = new AbilityType<>("testStart", StartTestAbility::new);
    public static final AbilityType<EntitySculptor, FailTestAbility> FAIL_TEST = new AbilityType<>("testFail", FailTestAbility::new);
    public static final AbilityType<EntitySculptor, PassTestAbility> PASS_TEST = new AbilityType<>("testPass", PassTestAbility::new);
    public static final AbilityType<EntitySculptor, AttackAbility> ATTACK_ABILITY = new AbilityType<>("attack", AttackAbility::new);
    public static final AbilityType<EntitySculptor, GuardAbility> GUARD_ABILITY = new AbilityType<>("guard", GuardAbility::new);
    public static final AbilityType<EntitySculptor, DisappearAbility> DISAPPEAR_ABILITY = new AbilityType<>("disappear", DisappearAbility::new);

    public static final AbilityType<EntitySculptor, SimpleAnimationAbility<EntitySculptor>> TALK_ABILITY = new AbilityType<>("talk", (type, entity) -> new SimpleAnimationAbility<>(type, entity, RawAnimation.begin().thenPlay("talk"), 27, true) {
        @Override
        public void start() {
            getUser().playSound(MMSounds.ENTITY_SCULPTOR_GREETING.get(), 1, 1);
            super.start();
        }
    });
    public static final AbilityType<EntitySculptor, SimpleAnimationAbility<EntitySculptor>> IDLE_ABILITY = new AbilityType<>("idle", (type, entity) -> new SimpleAnimationAbility<>(type, entity,RawAnimation.begin().thenPlay("idle_variation_1"), 88, true) {
        @Override
        public void tickUsing() {
            super.tickUsing();
            if (getTicksInUse() == 10) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_HM.get(), 1, 1);
            }
        }
    });
    public static final AbilityType<EntitySculptor, SimpleAnimationAbility<EntitySculptor>> LAUGH_ABILITY = new AbilityType<>("laugh", (type, entity) -> new SimpleAnimationAbility<>(type, entity,RawAnimation.begin().thenPlay("laugh"), 58, true) {
        @Override
        public void start() {
            getUser().playSound(MMSounds.ENTITY_SCULPTOR_LAUGH.get(), 1, 1);
            super.start();
        }
    });

    private static final EntityDataAccessor<ItemStack> DESIRES = SynchedEntityData.defineId(EntitySculptor.class, EntityDataSerializers.ITEM_STACK);
    private static final EntityDataAccessor<Boolean> IS_TRADING = SynchedEntityData.defineId(EntitySculptor.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Boolean> IS_FIGHTING = SynchedEntityData.defineId(EntitySculptor.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<UUID>> TESTING_PLAYER = SynchedEntityData.defineId(EntitySculptor.class, MMDataSerializers.OPTIONAL_UUID);

    private Player customer;
    private Player testingPlayer;
    private Optional<Double> prevPlayerVelY;
    private Optional<Vec3> prevPlayerPosition;
    private int ticksAcceleratingUpward;
    private boolean testing;
    private int testTimePassed;
    private boolean isTestObstructed;
    private boolean isTestObstructedSoFar;
    private int obstructionTestHeight;

    private int timeUntilHeal = 0;

    private EntityPillar.EntityPillarSculptor pillar;
    public int numLivePaths = 0;
    private HurtByTargetGoal hurtByTargetAI;

    protected Projectile guardProjectileTarget;

    public List<EntityBoulderSculptor> boulders = new ArrayList<>();

    public ItemStack heldStaff;

    public GeckoDynamicChain beardChain;

    private boolean hasPingedBlockThisPass = false;

    public EntitySculptor(EntityType<? extends MowzieEntity> type, Level world) {
        super(type, world);
        xpReward = 30;

        TEST_HEIGHT = ConfigHandler.COMMON.MOBS.SCULPTOR.testHeight.get();

        heldStaff = new ItemStack(ItemHandler.SCULPTOR_STAFF.get());

        if (world.isClientSide()) {
            beardChain = new GeckoDynamicChain(this);
            dynamicChains = new GeckoDynamicChain[] {
                    beardChain
            };
        }
    }

    private static RawAnimation HURT = RawAnimation.begin().thenPlay("hurt");

    @Override
    public AbilityType getHurtAbility() {
        return HURT_ABILITY;
    }

    @Override
    public AbilityType getDeathAbility() {
        return DIE_ABILITY;
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F, 0.06f) {
            public void start() {
                this.lookTime = this.adjustedTickDelay(80 + this.mob.getRandom().nextInt(80));
            }
        });
        goalSelector.addGoal(2, new UseAbilityAI<>(this, START_TEST, false));
        this.goalSelector.addGoal(1, new UseAbilityAI<>(this, DIE_ABILITY));
        this.goalSelector.addGoal(2, new UseAbilityAI<>(this, HURT_ABILITY, false));
        this.goalSelector.addGoal(4, new RunTestGoal(this));
        this.goalSelector.addGoal(3, new CombatBehaviorGoal(this));
        this.goalSelector.addGoal(2, new GuardBehaviorGoal(this));
        hurtByTargetAI = new HurtByTargetGoal(this) {

            @Override
            public void start() {
                super.start();
                if (mob instanceof EntitySculptor sculptor) {
                    sculptor.setTestingPlayer(null);
                    sculptor.setCustomer(null);
                }
            }

            @Override
            public boolean canUse() {
                return super.canUse() && getHealthRatio() < DEFENSE_HEALTH_THRESHOLD;
            }

            @Override
            public boolean canContinueToUse() {
                LivingEntity livingentity = this.mob.getTarget();
                if (livingentity == null) {
                    livingentity = this.targetMob;
                }

                if (livingentity == null) {
                    return false;
                } else if (!this.mob.canAttack(livingentity)) {
                    return false;
                } else {
                    Team team = this.mob.getTeam();
                    Team team1 = livingentity.getTeam();
                    if (team != null && team1 == team) {
                        return false;
                    } else {
                        double d0 = this.getFollowDistance();
                        double yDistMax = 70;
                        double yBase = mob.getY();
                        EntitySculptor sculptor = (EntitySculptor) this.mob;
                        if (sculptor.getPillar() != null) {
                            yBase = sculptor.getPillar().getY();
                        }
                        if (
                                this.mob.position().multiply(1, 0, 1).distanceToSqr(livingentity.position().multiply(1, 0, 1)) > d0 * d0 ||
                                livingentity.getY() < yBase - yDistMax ||
                                livingentity.getY() > mob.getY() + yDistMax
                        ) {
                            return false;
                        } else {
                            this.mob.setTarget(livingentity);
                            return true;
                        }
                    }
                }
            }
        };
        this.targetSelector.addGoal(3, hurtByTargetAI);
    }

    @Override
    protected void defineSynchedData(@NotNull SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DESIRES, new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.tryParse(ConfigHandler.COMMON.MOBS.SCULPTOR.whichItem.get())), ConfigHandler.COMMON.MOBS.SCULPTOR.howMany.get()));
        builder.define(IS_TRADING, false);
        builder.define(IS_FIGHTING, false);
        builder.define(TESTING_PLAYER, Optional.empty());
    }

    public static AttributeSupplier.Builder createAttributes() {
        return MowzieEntity.createAttributes().add(Attributes.ATTACK_DAMAGE, 10)
                .add(Attributes.MAX_HEALTH, 140)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1)
                .add(Attributes.FOLLOW_RANGE, 60);
    }

    private static RawAnimation TEST_OBSTRUCTED = RawAnimation.begin().thenLoop("test_obstructed");

    @Override
    protected <E extends GeoEntity> void loopingAnimations(AnimationTest<E> event) {
        event.controller().setTransitionTicks(10);
        if (isTestObstructed && !isFighting()) {
            controller.setAnimation(TEST_OBSTRUCTED);
        }
        else {
            super.loopingAnimations(event);
        }
//        if (event.controller() instanceof MowzieAnimationController mowzieAnimationController) {
//            mowzieAnimationController.checkAndReloadAnims();
//        }
//        event.controller().setAnimation(RawAnimation.begin().thenLoop("testStart"));
//        event.controller().setAnimationSpeed(1.0f);
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return MMSounds.ENTITY_SCULPTOR_HURT.get();
    }

    @Override
    public void playAmbientSound() {
        if (getActiveAbility() != null) return;
        if (!isFighting()) {
            if (isTestObstructed) {
                if (random.nextFloat() > 0.5) {
                    playSound(MMSounds.ENTITY_SCULPTOR_HM.get(), 1, 1);
                }
            }
            else {
                if (random.nextFloat() < 0.1) {
                    sendAbilityMessage(IDLE_ABILITY);
                }
                else if (getLookControl().isLookingAtTarget()) {
                    if (isTrading() && random.nextFloat() > 0.5) return;
                    if (random.nextFloat() > 0.4) {
                        if (!isTesting()) {
                            sendAbilityMessage(TALK_ABILITY);
                        }
                    }
                    else {
                        sendAbilityMessage(LAUGH_ABILITY);
                    }
                }
            }
        }
    }

    @Override
    public float getVoicePitch() {
        return 1;
    }

    @Override
    public boolean causeFallDamage(double p_147187_, float p_147188_, DamageSource p_147189_) {
        return false;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public void push(double x, double y, double z) {
        super.push(0, y, 0);
    }

    @Override
    public boolean canBePushedByEntity(Entity entity) {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IGNORE_ENTITY;
    }

    public void setDesires(ItemStack stack) {
        getEntityData().set(DESIRES, stack);
    }

    public ItemStack getDesires() {
        return getEntityData().get(DESIRES);
    }

    public boolean fulfillDesire(Slot input) {
        ItemStack desires = getDesires();
        if (canPayFor(input.getItem(), desires)) {
            input.remove(desires.getCount());
            return true;
        }
        return false;
    }

    @Override
    public boolean requiresCustomPersistence() {
        return true;
    }

    @Override
    public boolean hasBossBar() {
        return ConfigHandler.COMMON.MOBS.SCULPTOR.hasBossBar.get();
    }

    @Override
    public BossEvent.BossBarColor bossBarColor() {
        return BossEvent.BossBarColor.GREEN;
    }

    @Override
    protected MMBossInfoServer initBossInfo() {
        return new BossInfoSculptor(this);
    }

    @Override
    public void tick() {
        setDeltaMovement(0, getDeltaMovement().y, 0);
        super.tick();
        setDeltaMovement(0, getDeltaMovement().y, 0);

        if (testingPlayer == null && getTestingPlayerID().isPresent()) {
            testingPlayer = level().getPlayerByUUID(getTestingPlayerID().get());
            if (testingPlayer != null) testing = true;
        }

        if (testingPlayer != null) {
            getLookControl().setLookAt(testingPlayer);
        }
        else if (customer != null) {
            getLookControl().setLookAt(customer);
        }

        if (!testing && !isFighting()) {
            checkTestObstructedAtHeight(obstructionTestHeight + 1);

            int height = EntitySculptor.TEST_HEIGHT + 3;
            obstructionTestHeight = (obstructionTestHeight + 1) % height;
            if (obstructionTestHeight == 0) {
                isTestObstructed = isTestObstructedSoFar;
                isTestObstructedSoFar = false;
                hasPingedBlockThisPass = false;
            }
        }

        if (!level().isClientSide() && getTarget() == null) {
            timeUntilHeal--;
            if (ConfigHandler.COMMON.MOBS.SCULPTOR.healsOutOfBattle.get() && timeUntilHeal <= 0) heal(0.3f);
        }
        else {
            timeUntilHeal = HEAL_PAUSE;
        }

        if (isTesting()) {
            testTimePassed++;
        }
        else {
            testTimePassed = 0;
        }

        if (level().isClientSide()) {
            beardChain.setSimulating(pillar == null || pillar.isRemoved() || !getPillar().isFalling() && !getPillar().isRising());
        }

//        if (getActiveAbility() == null && tickCount % 60 == 0) {
//            sendAbilityMessage(PASS_TEST);
//        }

//        if (level().isClientSide() && dc != null && dc.p.length > 0 && dc.p[0] != null) {
//            for (int i = 0; i < dc.p.length; i++) {
//                ParticleRotation.FaceCamera faceCamera = new ParticleRotation.FaceCamera(0);
//                AdvancedParticleBase.spawnAlwaysVisibleParticle(level(), ParticleHandler.PIXEL.get(), 64, dc.p[i].x, dc.p[i].y, dc.p[i].z, 0, 0, 0, faceCamera, 1, 0.83f, 1, 0.39f, 1, 1, 1, true, false, new ParticleComponent[0]);
//            }
//        }

//        yBodyRot += 3;
//        yHeadRot = yBodyRot;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        timeUntilHeal = HEAL_PAUSE;
        if (getActiveAbilityType() == PASS_TEST || getActiveAbilityType() == DISAPPEAR_ABILITY) {
            return false;
        }
        return super.hurtServer(level, source, damage);
    }

    @Override
    public boolean isInvulnerable() {
        return super.isInvulnerable();
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    public boolean checkTestObstructed() {
        int height = EntitySculptor.TEST_HEIGHT + 3;
        hasPingedBlockThisPass = false;
        for (int i = 1; i < height; i++) {
            checkTestObstructedAtHeight(i);
            if (isTestObstructed) return true;
        }
        return false;
    }

    public boolean isTestObstructed() {
        return isTestObstructed;
    }

    private void checkTestObstructedAtHeight(int height) {
        BlockPos pos = blockPosition();
        int radius = EntitySculptor.TEST_RADIUS;
        for (int i = -radius; i < radius; i++) {
            for (int j = -radius; j < radius; j++) {
                Vec2 offset = new Vec2(i, j);
                BlockPos checkPos = pos.offset((int) offset.x, height, (int) offset.y);
                double testRadius = testRadiusAtHeight(height);
                if (offset.lengthSquared() < testRadius * testRadius) {
                    BlockState checkState = level().getBlockState(checkPos);
                    if (!(checkState.isAir() || checkState.is(Blocks.LIGHT))) {
                        isTestObstructed = true;
                        isTestObstructedSoFar = true;
                        if (level().isClientSide() && isPlayerInTestZone(MMCommon.PROXY.getLocalPlayer()) && blockHasExposedSide(checkPos)) {
                            MMCommon.PROXY.sculptorMarkBlock(this.getId(), checkPos);
                            ParticleRotation.FaceCamera faceCamera = new ParticleRotation.FaceCamera(0);
                            AdvancedParticleBase.spawnAlwaysVisibleParticle(level(), ParticleHandler.RING2, 64, checkPos.getX() + 0.5, checkPos.getY() + 0.5, checkPos.getZ() + 0.5, 0, 0, 0, faceCamera, 3.5F, 0.83f, 1, 0.39f, 1, 1, 20, true, false, new ParticleComponent[]{
                                    new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.ALPHA, ParticleComponent.KeyTrack.startAndEnd(0.7f, 0f), false),
                                    new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.SCALE, ParticleComponent.KeyTrack.startAndEnd(0f, 16.0f), false)
                            });
                            if (!hasPingedBlockThisPass) {
                                AdvancedParticleBase.spawnAlwaysVisibleParticle(level(), ParticleHandler.ORB2, 64, getX(), getY() + getBbHeight() / 2.0, getZ(), 0, 0, 0, faceCamera, 6F, 0.83f, 1, 0.39f, 0.7, 1, 30, true, false, new ParticleComponent[]{
                                        new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.POS_X, ParticleComponent.KeyTrack.startAndEnd((float) getX(), (float) (checkPos.getX() + 0.5)), false),
                                        new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.POS_Y, ParticleComponent.KeyTrack.startAndEnd((float) getY() + getBbHeight() / 2.0f, (float) (checkPos.getY() + 0.5)), false),
                                        new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.POS_Z, ParticleComponent.KeyTrack.startAndEnd((float) getZ(), (float) (checkPos.getZ() + 0.5)), false)
                                });
                                hasPingedBlockThisPass = true;
                            }
                        }
                    }
                }
            }
        }
    }

    private boolean blockHasExposedSide(BlockPos pos) {
        return !level().getBlockState(pos.north()).canOcclude() ||
                !level().getBlockState(pos.south()).canOcclude() ||
                !level().getBlockState(pos.east()).canOcclude() ||
                !level().getBlockState(pos.west()).canOcclude() ||
                !level().getBlockState(pos.above()).canOcclude() ||
                !level().getBlockState(pos.below()).canOcclude();
    }

    private void checkIfPlayerCheats() {
        if (testingPlayer == null) return;
        if (!isTesting() || testingPlayer.isCreative()) return;

        // Check if player moved too far away
        if (testingPlayer != null && testingPlayer.position().multiply(1, 0, 1).distanceTo(position().multiply(1, 0, 1)) > TEST_RADIUS + 4) {
            playerCheated();
            return;
        }
        if (testingPlayer != null && pillar != null && testingPlayer.getY() < pillar.getY() - 10) {
            playerCheated();
            return;
        }

        // Check if testing player is flying
        if (testingPlayer != null && testingPlayer.getAbilities().flying) {
            playerCheated();
            return;
        }
        if (testingPlayer.isInWater() && !testingPlayer.onGround()) {
            playerCheated();
            return;
        }
        if (testingPlayer != null && !testingPlayer.onGround()) {
            double playerVelY = testingPlayer.getDeltaMovement().y();
            if (prevPlayerVelY != null && prevPlayerVelY.isPresent()) {
                double acceleration = playerVelY - prevPlayerVelY.get();
                if (acceleration >= 0.0) {
                    ticksAcceleratingUpward++;
                }
                else if (ticksAcceleratingUpward > 0) {
                    ticksAcceleratingUpward--;
                }
                if (ticksAcceleratingUpward > 5) {
                    playerCheated();
                    return;
                }
            }
            prevPlayerVelY = Optional.of(playerVelY);
        }
        else {
            ticksAcceleratingUpward = 0;
            prevPlayerVelY = Optional.empty();
        }

        // Check if testing player teleported
        if (testingPlayer != null) {
            Vec3 currPosition = testingPlayer.position();
            if (prevPlayerPosition != null && prevPlayerPosition.isPresent()) {
                Vec3 predictedPosition = prevPlayerPosition.get().add(testingPlayer.getDeltaMovement());
                if (currPosition.distanceTo(predictedPosition) > 3.0) {
                    playerCheated();
                    return;
                }
            }
            prevPlayerPosition = Optional.of(testingPlayer.position());
        }
    }

    public void playerCheated() {
        if (isTesting() && testingPlayer != null && getActiveAbilityType() != FAIL_TEST && getActiveAbilityType() != PASS_TEST) {
            sendAbilityMessage(FAIL_TEST);
        }
    }

    public float playerProgress() {
        if (getPillar() == null || getTestingPlayer() == null) return 0;
        return Mth.clamp((float) (getTestingPlayer().getY() - getPillar().getY()) / (float) TEST_HEIGHT, 0f, 1f);
    }

    public static double testRadiusAtHeight(double height) {
        return TEST_RADIUS_BOTTOM + Math.pow(Math.min(height / (double) TEST_MAX_RADIUS_HEIGHT, 1), TEST_RADIUS_FALLOFF) * (TEST_RADIUS - TEST_RADIUS_BOTTOM);
    }

    public void setTrading(boolean trading) {
        entityData.set(IS_TRADING, trading);
    }

    public boolean isTrading() {
        return entityData.get(IS_TRADING);
    }

    public void setFighting(boolean fighting) {
        entityData.set(IS_FIGHTING, fighting);
    }

    public boolean isFighting() {
        return entityData.get(IS_FIGHTING);
    }

    public Player getCustomer() {
        return customer;
    }

    public void setCustomer(Player customer) {
        setTrading(customer != null);
        this.customer = customer;
    }

    public boolean isTesting() {
        return getTestingPlayerID().isPresent();
    }

    public boolean isTestPassed() {
        return getActiveAbilityType() == PASS_TEST;
    }

    public boolean isTestFailed() {
        return getActiveAbilityType() == FAIL_TEST;
    }

    public boolean isTestOver() {
        return isTestPassed() || isTestFailed();
    }

    public Optional<UUID> getTestingPlayerID() {
        return getEntityData().get(TESTING_PLAYER);
    }

    public void setTestingPlayerID(UUID playerID) {
        if (playerID == null) getEntityData().set(TESTING_PLAYER, Optional.empty());
        else getEntityData().set(TESTING_PLAYER, Optional.of(playerID));
    }

    public void setTestingPlayer(Player testingPlayer) {
        this.testingPlayer = testingPlayer;
        setTestingPlayerID(testingPlayer == null ? null : testingPlayer.getUUID());

        if (testingPlayer != null) {
            PlayerData data = DataHandler.getData(testingPlayer, DataHandler.PLAYER_DATA);
            data.setTestingSculptor(this);
        }
    }

    public Player getTestingPlayer() {
        return this.testingPlayer;
    }

    public void openGUI(Player playerEntity) {
        setCustomer(playerEntity);
        MMCommon.PROXY.setReferencedMob(this);
        if (!this.level().isClientSide() && getTarget() == null && isAlive()) {
            playerEntity.openMenu(new MenuProvider() {
                @Override
                public AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
                    return new ContainerSculptorTrade(id, EntitySculptor.this, playerInventory);
                }

                @Override
                public Component getDisplayName() {
                    return EntitySculptor.this.getDisplayName();
                }
            });
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isTesting() && getPillar() != null && !getPillar().isRising()) {
            if (player == testingPlayer && getActiveAbilityType() != FAIL_TEST && player.distanceToSqr(this) <= 20) {
                sendAbilityMessage(PASS_TEST);

                if (player instanceof ServerPlayer serverPlayer) {
                    AdvancementHandler.SCULPTOR_CHALLENGE_TRIGGER.get().trigger(serverPlayer);
                }
                return InteractionResult.SUCCESS;
            }
        }
        else {
            if (canTradeWith(player) && getTarget() == null && isAlive()) {
                openGUI(player);
                sendAbilityMessage(TALK_ABILITY);
                return InteractionResult.SUCCESS;
            }
        }
        return InteractionResult.PASS;
    }

    public boolean canTradeWith(Player player) {
        return !isTrading() && !(getHealth() <= 0) && !testing;
    }

    public boolean doesItemSatisfyDesire(ItemStack stack) {
        return canPayFor(stack, getDesires());
    }

    private static boolean canPayFor(ItemStack stack, ItemStack worth) {
        return stack.getItem() == worth.getItem() && stack.getCount() >= worth.getCount();
    }

    public EntityPillar.EntityPillarSculptor getPillar() {
        return pillar;
    }

    public void setPillar(EntityPillar.EntityPillarSculptor pillar) {
        this.pillar = pillar;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        super.registerControllers(controllers);
        controller.setSoundKeyframeHandler(state -> {
            String sound = state.getKeyframeData().getSound();
            if (sound.equals("make_gauntlet_effects")) {
                this.level().playSound(MMCommon.PROXY.getLocalPlayer(), getX(), getY(), getZ(), MMSounds.ENTITY_SCULPTOR_MAKE_GAUNTLET_EFFECTS.get(), SoundSource.NEUTRAL, 1, 1);
            }
            else if (sound.equals("make_gauntlet_piece")) {
                this.level().playSound(MMCommon.PROXY.getLocalPlayer(), getX(), getY(), getZ(), MMSounds.ENTITY_SCULPTOR_MAKE_GAUNTLET_PIECE.get(), SoundSource.NEUTRAL, 1, 0.7f + 0.6f * random.nextFloat());
            }
            else if (sound.equals("clap1")) {
                this.level().playSound(MMCommon.PROXY.getLocalPlayer(), getX(), getY(), getZ(), MMSounds.ENTITY_SCULPTOR_CLAP.get(), SoundSource.NEUTRAL, 1, 0.7f + 0.6f * random.nextFloat());
            }
        });
    }

    @Override
    public AbilityType<?, ?>[] getAbilities() {
        return new AbilityType[] {START_TEST, FAIL_TEST, PASS_TEST, HURT_ABILITY, DIE_ABILITY, ATTACK_ABILITY, GUARD_ABILITY, DISAPPEAR_ABILITY, TALK_ABILITY, IDLE_ABILITY, LAUGH_ABILITY};
    }

    @Override
    public void addAdditionalSaveData(ValueOutput compound) {
        super.addAdditionalSaveData(compound);
        if (testingPlayer != null && getTestingPlayerID().isPresent()) {
            compound.store("TestingPlayer", UUIDUtil.CODEC, getTestingPlayerID().get());
            compound.putInt("NumLivePaths", numLivePaths);
        }
        compound.putInt("TestTimePassed", testTimePassed);
    }

    @Override
    public void readAdditionalSaveData(ValueInput compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("TestingPlayer")) {
            testing = true;
            setTestingPlayerID(compound.read("TestingPlayer", UUIDUtil.CODEC).orElse(null));
            numLivePaths = compound.getIntOr("NumLivePaths", 0);
        }
        testTimePassed = compound.getIntOr("TestTimePassed", 0);
    }

    public boolean isPlayerInTestZone(Player player) {
        if (player == null) {
            return false;
        }

        double yDistMax = 12;
        double yBase = getY();
        if (getPillar() != null) {
            yBase = getPillar().getY();
        }
        return player.position().multiply(1, 0, 1).distanceToSqr(this.position().multiply(1, 0, 1)) < (TEST_RADIUS * TEST_RADIUS + 9) &&
                player.getY() > yBase - yDistMax &&
                player.getY() < yBase + TEST_HEIGHT + yDistMax;
    }

    @Override
    protected int getDeathDuration() {
        AbilityType deathAbilityType = getDeathAbility();
        Ability<?>deathAbility = getAbility(deathAbilityType);
        if (deathAbility == null || !deathAbility.isUsing()) {
            return 9;
        }
        else if (deathAbility.getCurrentSection().sectionType == AbilitySection.AbilitySectionType.RECOVERY) {
            return deathAbility.getTicksInUse() - deathAbility.getTicksInSection() + 84;
        }
        return 94;
    }

    @Override
    protected @NotNull ResourceKey<LootTable> getDefaultLootTable() {
        return LootTableHandler.SCULPTOR;
    }

    public int getTestTimePassed() {
        return testTimePassed;
    }

    public int getMaxTestTime() {
        return ConfigHandler.COMMON.MOBS.SCULPTOR.testTimeLimit.get() * 20;
    }

    @Override
    protected ConfigHandler.CombatConfig getCombatConfig() {
        return ConfigHandler.COMMON.MOBS.SCULPTOR.combatConfig;
    }

    @Override
    public boolean hasBossMusic() {
        return true;
    }

    @Override
    public BossMusic<?> getBossMusic() {
        return BossMusicPlayer.SCULPTOR_MUSIC;
    }

    @Override
    protected boolean canPlayMusic() {
        if (isTesting() && !isTestFailed()) return true;
        return super.canPlayMusic();
    }

    @Override
    public boolean canPlayerHearMusic(Player player) {
        return player != null
                && (canAttack(player) || isTesting())
                && distanceTo(player) < 2500;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }

    public static class StartTestAbility extends Ability<EntitySculptor> {
        private static int MAX_RANGE_TO_GROUND = 12;

        private BlockPos spawnPillarPos;
        private BlockState spawnPillarBlock;

        public StartTestAbility(AbilityType<EntitySculptor, StartTestAbility> abilityType, EntitySculptor user) {
            super(abilityType, user, new AbilitySection[] {
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.STARTUP, 18),
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.ACTIVE, 34)
            });
        }

        @Override
        public boolean tryAbility() {
            Vec3 from = getUser().position();
            Vec3 to = from.subtract(0, MAX_RANGE_TO_GROUND, 0);
            BlockHitResult result = getUser().level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, getUser()));
            if (result.getType() != HitResult.Type.MISS) {
                this.spawnPillarPos = result.getBlockPos();
                this.spawnPillarBlock = getUser().level().getBlockState(spawnPillarPos);
                if (result.getDirection() != Direction.UP) {
                    BlockState blockAbove = getUser().level().getBlockState(spawnPillarPos.above());
                    if (blockAbove.isSuffocating(getUser().level(), spawnPillarPos.above()) || blockAbove.isAir())
                        return false;
                }
                return true;
            }
            return false;
        }

        private static final RawAnimation TEST_START_ANIM = RawAnimation.begin().then("testStart", LoopType.PLAY_ONCE);
        @Override
        public void start() {
            super.start();
            playAnimation(TEST_START_ANIM);
            getUser().prevPlayerPosition = Optional.empty();
            getUser().prevPlayerVelY = Optional.empty();
        }

        public static void placeStartingBoulders(EntitySculptor sculptor) {
            if (sculptor.pillar == null) return;
            RandomSource rand = sculptor.getRandom();
            int numStartBoulders = rand.nextInt(2, 5);
            float angleOffset = rand.nextFloat() * (float) (2f * Math.PI);
            for (int i = 0; i < numStartBoulders; i++) {
                float angleInc = (float) (2f * Math.PI) / ((float) numStartBoulders * 2f);
                float angle = angleOffset + angleInc * (i * 2) + rand.nextFloat() * angleInc;
                Vec3 spawnBoulderPos = sculptor.pillar.position().add(new Vec3(rand.nextFloat() * 3 + 3, 0, 0).yRot(angle));
                EntityBoulderSculptor boulderPlatform = new EntityBoulderSculptor(EntityHandler.BOULDER_SCULPTOR.get(), sculptor.level(), sculptor, Blocks.STONE.defaultBlockState(), BlockPos.ZERO, EntityGeomancyBase.GeomancyTier.MEDIUM);
                boulderPlatform.setPos(spawnBoulderPos.add(0, 1, 0));
                if (i == 0) boulderPlatform.setMainPath();
                sculptor.level().addFreshEntity(boulderPlatform);
            }
            sculptor.numLivePaths = numStartBoulders;
        }

        @Override
        protected void beginSection(AbilitySection section) {
            super.beginSection(section);
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.STARTUP) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_TEST_START.get(), 1, 1);
            }
            if (!getUser().level().isClientSide() && section.sectionType == AbilitySection.AbilitySectionType.ACTIVE && spawnPillarPos != null) {

                if (spawnPillarBlock == null || !EffectGeomancy.isBlockUseable(spawnPillarBlock)) spawnPillarBlock = Blocks.STONE.defaultBlockState();
                getUser().pillar = new EntityPillar.EntityPillarSculptor(EntityHandler.PILLAR_SCULPTOR.get(), getUser().level(), getUser(), Blocks.STONE.defaultBlockState(), spawnPillarPos);
                getUser().pillar.setTier(EntityGeomancyBase.GeomancyTier.SMALL);
                getUser().pillar.setPos(spawnPillarPos.getX() + 0.5F, spawnPillarPos.getY() + 1, spawnPillarPos.getZ() + 0.5F);
                getUser().pillar.setDoRemoveTimer(false);
                if (getUser().pillar.checkCanSpawn()) {
                    getUser().level().addFreshEntity(getUser().pillar);
                }

                placeStartingBoulders(getUser());
            }
        }

        @Override
        public void tickUsing() {
            super.tickUsing();
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.ACTIVE) {
                List<LivingEntity> livingEntities = getUser().getEntityLivingBaseNearby(5, 5, 5, 5);
                for (LivingEntity livingEntity : livingEntities) {
                    Vec3 userPos = getUser().position().multiply(1, 0, 1);
                    Vec3 entityPos = livingEntity.position().multiply(1, 0, 1);
                    Vec3 vec = userPos.subtract(entityPos).normalize().scale(-Math.min(1.0 / userPos.distanceToSqr(entityPos), 2));
                    livingEntity.push(vec.x, vec.y, vec.z);
                }
            }
        }

        @Override
        public boolean canCancelActiveAbility() {
            return true;
        }
    }

    public static abstract class EndTestAbility extends Ability<EntitySculptor> {

        public EndTestAbility(AbilityType<EntitySculptor, ? extends EndTestAbility> abilityType, EntitySculptor user, int recoveryDuration) {
            super(abilityType, user, new AbilitySection[] {
                    new AbilitySection.AbilitySectionInfinite(AbilitySection.AbilitySectionType.ACTIVE),
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.RECOVERY, recoveryDuration)
            });
        }

        @Override
        public boolean tryAbility() {
            return true;//getUser().pillar != null;
        }

        @Override
        public void start() {
            super.start();
            playStartingAnimation();
            if (getUser().pillar != null) getUser().pillar.startFalling();
            getUser().testing = false;
        }

        @Override
        public void tickUsing() {
            super.tickUsing();
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.ACTIVE) {
                if (!getUser().level().isClientSide() && getUser().pillar != null && getUser().pillar.getHeight() > 1) {
                    getUser().setPos(getUser().pillar.position().add(0, getUser().pillar.getHeight()+0.2, 0));
                }
                if (getUser().pillar == null || getUser().pillar.isRemoved()) {
                    AbilityHandler.INSTANCE.sendJumpToSectionMessage(getUser(), this.getAbilityType(), 1);
                }
            }
        }

        @Override
        protected boolean canContinueUsing() {
            return super.canContinueUsing() && getUser().getTarget() == null;
        }

        @Override
        public void end() {
            super.end();
            if (getUser() != null) {
                getUser().pillar = null;
                getUser().setTestingPlayer(null);
                getUser().testing = false;
                getUser().numLivePaths = 0;
            }
        }

        @Override
        public boolean canCancelActiveAbility() {
            return true;
        }

        @Override
        protected void beginSection(AbilitySection section) {
            super.beginSection(section);
            if (section.sectionType == AbilitySection.AbilitySectionType.RECOVERY) {
                playFinishingAnimation();
            }
        }

        protected abstract void playFinishingAnimation();

        protected abstract void playStartingAnimation();

    }

    public static class FailTestAbility extends EndTestAbility {
        public FailTestAbility(AbilityType<EntitySculptor, ? extends EndTestAbility> abilityType, EntitySculptor user) {
            super(abilityType, user, 30);
        }

        private static final RawAnimation TEST_FAIL_START = RawAnimation.begin().then("test_fail_start", LoopType.HOLD_ON_LAST_FRAME);
        private static RawAnimation TEST_FAIL_END = RawAnimation.begin().thenLoop("test_fail_end");

        @Override
        protected void playStartingAnimation() {
            playAnimation(TEST_FAIL_START);
        }

        @Override
        protected void playFinishingAnimation() {
            playAnimation(TEST_FAIL_END);
            getUser().playSound(MMSounds.ENTITY_SCULPTOR_DISAPPOINT.get());
        }
    }

    public static class PassTestAbility extends EndTestAbility {

        public PassTestAbility(AbilityType<EntitySculptor, PassTestAbility> abilityType, EntitySculptor user) {
            super(abilityType, user, 150);
        }

        @Override
        public void start() {
            getUser().setPermanentlyInvulnerable(true);
            if (getUser().testingPlayer != null) {
                List<EntityBoulderSculptor> platforms = getUser().level().getEntitiesOfClass(EntityBoulderSculptor.class, getUser().testingPlayer.getBoundingBox().expandTowards(0, -6, 0));
                if (!platforms.isEmpty()) {
                    EntityBoulderSculptor platformBelowPlayer = platforms.get(0);
                    platformBelowPlayer.descend();
                }

                getUser().testingPlayer.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, (int) (TEST_HEIGHT / 5f) * 20, 0, false, false));
            }
            super.start();
        }

        @Override
        public void tickUsing() {
            super.tickUsing();
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.ACTIVE && getTicksInSection() == 15) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_CONGRATS.get());
            }
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.RECOVERY && getTicksInSection() == 40) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_MAKE_GAUNTLET.get());
            }

            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.RECOVERY && getTicksInSection() == 134 && !getUser().level().isClientSide()) {
                dropFromLootTable();
            }

            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.ACTIVE && getTicksInSection() % 9 == 0) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_CLAP.get(), 1, 0.8f + getUser().random.nextFloat() * 0.3f);
            }
        }

        protected void dropFromLootTable() {
            ResourceKey<LootTable> resourcekey = LootTableHandler.SCULPTOR_TEST;
            LootTable loottable = getUser().level().getServer().reloadableRegistries().getLootTable(resourcekey);
            DamageSource damageSource = getUser().damageSources().genericKill();
            if (getUser().getTestingPlayer() != null) {
                getUser().getTestingPlayer().damageSources().genericKill();
            }
            LootParams.Builder lootparams$builder = new LootParams.Builder((ServerLevel)getUser().level())
                    .withParameter(LootContextParams.THIS_ENTITY, getUser())
                    .withParameter(LootContextParams.ORIGIN, getUser().position())
                    .withParameter(LootContextParams.DAMAGE_SOURCE, damageSource)
                    .withOptionalParameter(LootContextParams.ATTACKING_ENTITY, damageSource.getEntity())
                    .withOptionalParameter(LootContextParams.DIRECT_ATTACKING_ENTITY, damageSource.getDirectEntity());
            if (getUser().getTestingPlayer() != null) {
                lootparams$builder = lootparams$builder.withParameter(LootContextParams.LAST_DAMAGE_PLAYER, getUser().getTestingPlayer())
                        .withLuck(getUser().getTestingPlayer().getLuck());
            }

            LootParams lootparams = lootparams$builder.create(LootContextParamSets.ENTITY);
            loottable.getRandomItems(lootparams, getUser().getLootTableSeed(), this::spawnAtLocationInDirection);
        }

        @Nullable
        public ItemEntity spawnAtLocationInDirection(ItemStack stack) {
            Vec3 polarOffset = new Vec3(1.2, 0, 0).yRot((float)Math.toRadians(-getUser().yBodyRot - 90));
            Vec3 itemPos = getUser().position().add(0, 1.2, 0).add(polarOffset);
            Vec3 itemVelocity = new Vec3(0.1f, 0.1f, 0).yRot((float)Math.toRadians(-getUser().yBodyRot - 90));
            ItemEntity itementity = new ItemEntity(getUser().level(), itemPos.x, itemPos.y, itemPos.z, stack, itemVelocity.x, itemVelocity.y, itemVelocity.z);
            itementity.setDefaultPickUpDelay();
            if (getUser().captureDrops() != null) {
                getUser().captureDrops().add(itementity);
            }
            else {
                getUser().level().addFreshEntity(itementity);
            }
            return itementity;
        }

        @Override
        public boolean canCancelActiveAbility() {
            return true;
        }

        private static final RawAnimation TEST_PASS_START = RawAnimation.begin().then("test_pass_start", LoopType.HOLD_ON_LAST_FRAME);
        private static RawAnimation TEST_PASS_END = RawAnimation.begin().thenLoop("test_pass_end");

        @Override
        protected void playStartingAnimation() {
            playAnimation(TEST_PASS_START);
        }

        @Override
        protected void playFinishingAnimation() {
            playAnimation(TEST_PASS_END);
        }

        @Override
        public void end() {
            super.end();
            if (ConfigHandler.COMMON.MOBS.SCULPTOR.disappearAfterReward.get()) {
                AbilityHandler.INSTANCE.sendAbilityMessage(getUser(), DISAPPEAR_ABILITY);
            }
        }
    }

    public static class AttackAbility extends Ability<EntitySculptor> {
        private EntityBoulderSculptor boulderToFire;
        private Vec3 prevTargetPos;
        private static final int STARTUP_TIME = 5;

        private enum WhichHand {
            NONE,
            LEFT,
            RIGHT
        }
        private WhichHand whichHand = WhichHand.NONE;

        public AttackAbility(AbilityType abilityType, EntitySculptor user) {
            super(abilityType, user, new AbilitySection[] {
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.STARTUP, STARTUP_TIME),
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.ACTIVE, 7),
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.RECOVERY, 11)
            });
        }

        private static RawAnimation ATTACK_START = RawAnimation.begin().thenPlayAndHold("attack_start");
        private static RawAnimation ATTACK_LEFT = RawAnimation.begin().thenPlayAndHold("attack_left");
        private static RawAnimation ATTACK_RIGHT = RawAnimation.begin().thenPlayAndHold("attack_right");
        private static RawAnimation ATTACK_LEFT_END = RawAnimation.begin().thenPlayAndHold("attack_left_end");
        private static RawAnimation ATTACK_RIGHT_END = RawAnimation.begin().thenPlayAndHold("attack_right_end");

        @Override
        public void start() {
            super.start();
        }

        @Override
        public boolean canUse() {
            LivingEntity target = getUser().getTarget();
            if (target != null) {
                Collections.shuffle(getUser().boulders);
                for (EntityBoulderSculptor boulder : getUser().boulders) {
                    if (boulder == null) continue;
                    if (boulder.isTravelling()) continue;
                    if (boulder.isRemoved()) continue;
                    if (!boulder.isFinishedRising()) continue;
                    if (!boulder.isActive()) continue;
                    if (boulder.position().add(0, boulder.getBbHeight(), 0).distanceToSqr(target.position()) < 9) continue;
                    Vec3 vecBetweenSculptorAndTarget = getUser().getTarget().position().subtract(getUser().position()).normalize();
                    Vec3 vecBetweenSculptorAndBoulder = boulder.position().subtract(getUser().position()).normalize();
                    if (vecBetweenSculptorAndBoulder.dot(vecBetweenSculptorAndTarget) > 0.5) {
                        boulderToFire = boulder;
                        break;
                    }
                }
                if (boulderToFire == null) return false;
                prevTargetPos = target.position().add(0, target.getBbHeight() / 2.0, 0);
                return super.canUse();
            }
            return false;
        }

        @Override
        public boolean canCancelSelf() {
            return true;
        }

        @Override
        public boolean canCancelActiveAbility() {
            return getUser().getActiveAbilityType() == ATTACK_ABILITY;
        }

        @Override
        public void tickUsing() {
            super.tickUsing();
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.STARTUP && getTicksInSection() == 4) {
                if (getUser().random.nextFloat() > 0.66) {
                    getUser().playSound(MMSounds.ENTITY_SCULPTOR_ATTACK.get(), 2, 0.95f + getUser().random.nextFloat() * 0.1f);
                }
            }
        }

        @Override
        protected void beginSection(AbilitySection section) {
            super.beginSection(section);

            if (section.sectionType == AbilitySection.AbilitySectionType.STARTUP) {
                if (whichHand == WhichHand.NONE) {
                    playAnimation(ATTACK_START);
                    whichHand = WhichHand.LEFT;
                }
                else if (whichHand == WhichHand.LEFT) {
                    playAnimation(ATTACK_RIGHT);
                    whichHand = WhichHand.RIGHT;
                }
                else {
                    playAnimation(ATTACK_LEFT);
                    whichHand = WhichHand.LEFT;
                }
            }

            if (!getUser().level().isClientSide() && getUser().getTarget() != null) {
                LivingEntity target = getUser().getTarget();
                if (section.sectionType == AbilitySection.AbilitySectionType.ACTIVE) {
                    shootBoulderAtTarget(target, prevTargetPos, boulderToFire, 0.93f);
                    boulderToFire = null;
                }
            }

            if (section.sectionType == AbilitySection.AbilitySectionType.RECOVERY) {
                if (!getUser().level().isClientSide() && getUser().getTarget() != null && canUse()) {
                    AbilityHandler.INSTANCE.sendJumpToSectionMessage(getUser(), this.getAbilityType(), 0);
                }
                else {
                    if (whichHand == WhichHand.LEFT) {
                        playAnimation(ATTACK_LEFT_END);
                    }
                    else {
                        playAnimation(ATTACK_RIGHT_END);
                    }
                }
            }
        }

        @Override
        public void end() {
            super.end();
            whichHand = WhichHand.NONE;
        }

        public static void shootBoulderAtTarget(LivingEntity target, Vec3 prevTargetPos, EntityBoulderProjectile boulderToFire, float timeScale) {
            if (boulderToFire == null) {
                return;
            }
            Vec3 targetPos = target.position().add(0, target.getBbHeight() / 2.0, 0);
            double timeToReach = boulderToFire.position().subtract(targetPos).length() / boulderToFire.getSpeed();
            Vec3 targetMovement = targetPos.subtract(prevTargetPos).scale(timeToReach * timeScale * 1.0/4.0);
            targetMovement = targetMovement.multiply(1, 0, 1);
            Vec3 futureTargetPos = targetPos.add(targetMovement);
            Vec3 projectileMid = boulderToFire.position().add(0, boulderToFire.getBbHeight() / 2.0, 0);
            Vec3 shootVec = futureTargetPos.subtract(projectileMid).normalize();
            boulderToFire.shoot(shootVec.scale(boulderToFire.getSpeed()));
        }
    }

    public static class SculptorDieAbility extends Ability<EntitySculptor> {
        private static AbilitySection.AbilitySectionDuration END_SECTION = new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.RECOVERY, 85);

        public SculptorDieAbility(AbilityType abilityType, EntitySculptor user) {
            super(abilityType, user, new AbilitySection[] {
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.STARTUP, 9),
                    new AbilitySection.AbilitySectionInfinite(AbilitySection.AbilitySectionType.ACTIVE),
                    END_SECTION
            });
        }

        private static final RawAnimation DEATH_START = RawAnimation.begin().thenPlayAndHold("death_start");
        private static final RawAnimation DEATH_END = RawAnimation.begin().thenPlayAndHold("death_end");

        @Override
        public void start() {
            super.start();
            playAnimation(DEATH_START);
            getUser().playHurtSound(getUser().damageSources().generic());
        }

        @Override
        public void tickUsing() {
            super.tickUsing();
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.ACTIVE) {
                if (getUser().onGround()) nextSection();
            }

            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.RECOVERY && getTicksInSection() == 20) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_DEATH.get());
            }
        }

        @Override
        protected void beginSection(AbilitySection section) {
            super.beginSection(section);
            if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.RECOVERY) {
                playAnimation(DEATH_END);
                getUser().playSound(MMSounds.MISC_GROUNDHIT_1.get(), 1, 1.2f);
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_HURT.get());
            }
        }

        @Override
        public boolean canCancelActiveAbility() {
            return true;
        }
    }

    public static class DisappearAbility extends SimpleAnimationAbility<EntitySculptor> {
        private static final RawAnimation DISAPPEAR = RawAnimation.begin().thenPlay("disappear");

        public DisappearAbility(AbilityType abilityType, EntitySculptor user) {
            super(abilityType, user, DISAPPEAR, 80);
        }

        @Override
        public void start() {
            super.start();
            if (getUser().level() instanceof ServerLevel) {
                ItemStack heldStaff = getUser().heldStaff;
                ItemSculptorStaff staffItem = (ItemSculptorStaff) heldStaff.getItem();
                staffItem.triggerAnim(getUser(), GeoItem.getOrAssignId(heldStaff, (ServerLevel) getUser().level()), ItemSculptorStaff.CONTROLLER_NAME, ItemSculptorStaff.DISAPPEAR_ANIM_NAME);
            }
        }

        @Override
        public void tickUsing() {
            super.tickUsing();
            int start = 1;
            int end = 70;
            if (getLevel().isClientSide() && getTicksInUse() > start && getTicksInUse() < end) {
                float a = (getTicksInUse() - (float) start) / (float)(end - start);
                float spawnRate = 15.0f * (float) Math.pow(2, -(Math.pow(a - 0.5, 2) / 0.05));
                Vec3 windForce = new Vec3(1, 0, 0).yRot((float)Math.toRadians(-getUser().yBodyRot));
                windForce = windForce.add(0, 0.5, 0).normalize().scale(0.01);
                for (int i = 0; i < (int)spawnRate; i++) {
                    AABB bounds = getUser().getBoundingBox();
                    float x = (float) (getUser().getX() + getUser().random.nextGaussian() * (bounds.maxX - bounds.minX)/3.0);
                    float y = (float) (getUser().getY() + getUser().random.nextGaussian() * (bounds.maxY - bounds.minY)/5.0 + getUser().getBbHeight()/2.0);
                    float z = (float) (getUser().getZ() + getUser().random.nextGaussian() * (bounds.maxZ - bounds.minZ)/3.0);
                    double colorVariation = getUser().random.nextDouble() * 10;
                    double yaw = getUser().random.nextDouble() * Math.PI/2d;
                    double pitch = getUser().random.nextDouble() * Math.PI/2d;
                    double roll = getUser().random.nextDouble() * Math.PI/2d;
                    AdvancedParticleBase.spawnParticle(getUser().level(), ParticleHandler.LEAF, x, y, z, 0, 0, 0, false, yaw, pitch, roll, 0, 1f, (247d + colorVariation) / 256d, (185d + colorVariation) / 256d, (220d + colorVariation) / 256d, 1, 0.9, 35 + getUser().random.nextFloat() * 20, false, true, new ParticleComponent[]{
                            new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.SCALE, new ParticleComponent.KeyTrack(
                                    new float[]{0, 1f, 0},
                                    new float[]{0, 0.5f, 1}
                            ), false),
                            new ParticleComponent.CurlNoise(0.01f, 4f),
                            new ParticleComponent.ForceOverTime(windForce),
                            new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.YAW, new ParticleComponent.Constant(0.04f), true),
                            new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.PITCH, new ParticleComponent.Constant(0.025f), true),
                            new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.ROLL, new ParticleComponent.Constant(0.01f), true)
                    });
                }
                for (int i = 0; i < (int)spawnRate / 2; i++) {
                    AABB bounds = getUser().getBoundingBox();
                    float x = (float) (getUser().getX() + getUser().random.nextGaussian() * (bounds.maxX - bounds.minX)/3.0);
                    float y = (float) (getUser().getY() + getUser().random.nextGaussian() * (bounds.maxY - bounds.minY)/5.0 + getUser().getBbHeight()/2.0);
                    float z = (float) (getUser().getZ() + getUser().random.nextGaussian() * (bounds.maxZ - bounds.minZ)/3.0);
                    AdvancedParticleBase.spawnParticle(getUser().level(), ParticleHandler.PIXEL, x, y, z, 0, 0, 0, true, 0, 0 ,0, 0, 1f, 255d / 256d, 248d / 256d, 148d / 256d, 1, 0.9, 35 + getUser().random.nextFloat() * 20, true, true, new ParticleComponent[]{
                            new ParticleComponent.PropertyControl(ParticleComponent.PropertyControl.EnumParticleProperty.SCALE, new ParticleComponent.KeyTrack(
                                    new float[]{0, 2f, 0},
                                    new float[]{0, 0.5f, 1}
                            ), false),
                            new ParticleComponent.CurlNoise(0.01f, 4f),
                            new ParticleComponent.ForceOverTime(windForce),
                    });
                }
            }

            if (getTicksInUse() == 8) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_DISAPPEAR_EFFECTS.get());
            }
            if (getTicksInUse() == 15) {
                getUser().playSound(MMSounds.ENTITY_SCULPTOR_DISAPPEAR.get());
            }
        }

        @Override
        public void end() {
            super.end();
            getUser().remove(RemovalReason.KILLED);
        }

        @Override
        public boolean canCancelActiveAbility() {
            return false;
        }
    }

    public static class GuardAbility extends Ability<EntitySculptor> {
        private EntityBoulderProjectile boulder;
        private UUID boulderID;
        private Entity target;
        private Vec3 prevTargetPos;

        public GuardAbility(AbilityType abilityType, EntitySculptor user) {
            super(abilityType, user, new AbilitySection[] {
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.STARTUP, 11),
                    new AbilitySection.AbilitySectionInstant(AbilitySection.AbilitySectionType.ACTIVE),
                    new AbilitySection.AbilitySectionDuration(AbilitySection.AbilitySectionType.RECOVERY, 17)
            });
        }

        private static final RawAnimation BLOCK = RawAnimation.begin().thenPlay("guard");

        @Override
        public void start() {
            super.start();
            playAnimation(BLOCK);
            if (!getUser().level().isClientSide()) {
                target = getUser().guardProjectileTarget.getOwner();
                if (target != null) {
                    prevTargetPos = target.position().add(0, target.getBbHeight() / 2.0, 0);
                }
            }
        }

        @Override
        public void tickUsing() {
            super.tickUsing();
            if (getBoulder() != null && target != null) {
                getUser().getLookControl().setLookAt(target, 60f, 60f);
            }
        }

        @Override
        protected void beginSection(AbilitySection section) {
            super.beginSection(section);
            if (!getUser().level().isClientSide()) {
                if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.STARTUP) {
                    boulder = new EntityBoulderProjectile(EntityHandler.BOULDER_PROJECTILE.get(), getUser().level(), getUser(), Blocks.STONE.defaultBlockState(), BlockPos.ZERO, EntityGeomancyBase.GeomancyTier.SMALL);

                    Vec3 betweenSculptorAndProjectile = getUser().guardProjectileTarget.position().subtract(getUser().position()).normalize();
                    boulder.setPos(getUser().position().add(0, getUser().getBbHeight() / 2f, 0).add(betweenSculptorAndProjectile.scale(2.0f).subtract(0, boulder.getBbHeight()/2.0f, 0)));

                    boulder.activate();
                    getUser().level().addFreshEntity(boulder);
                    boulderID = boulder.getUUID();
                } else if (getCurrentSection().sectionType == AbilitySection.AbilitySectionType.ACTIVE && getBoulder() != null) {
                    if (target != null && !target.isRemoved() && target instanceof LivingEntity) {
                        AttackAbility.shootBoulderAtTarget((LivingEntity) target, prevTargetPos, getBoulder(), 0.45f);
                        getUser().playSound(MMSounds.ENTITY_SCULPTOR_ATTACK.get(), 2, 0.95f + getUser().random.nextFloat() * 0.1f);
                    }
                    else {
                        getBoulder().explode();
                    }
                }
            }
        }

        @Override
        public CompoundTag writeNBT() {
            CompoundTag nbt = super.writeNBT();
            if (boulderID != null) {
                nbt.store("boulder_guard", UUIDUtil.CODEC, boulderID);
            }
            return nbt;
        }

        @Override
        public void readNBT(Tag nbt) {
            super.readNBT(nbt);
            CompoundTag compound = (CompoundTag) nbt;
            if (compound.read("boulder_guard", UUIDUtil.CODEC).isPresent()) {
                boulderID = compound.read("boulder_guard", UUIDUtil.CODEC).orElse(null);
            }
        }

        public EntityBoulderProjectile getBoulder() {
            if (boulder != null && !boulder.isRemoved()) {
                return boulder;
            }
            else if (boulderID != null && getUser().level() instanceof ServerLevel) {
                Entity entity = ((ServerLevel) getUser().level()).getEntity(boulderID);
                if (entity instanceof EntityBoulderProjectile) {
                    boulder = (EntityBoulderProjectile) entity;
                }
                return boulder;
            }
            return null;
        }

        @Override
        public boolean canCancelActiveAbility() {
            return getUser().getActiveAbilityType() == ATTACK_ABILITY || getUser().getActiveAbilityType() == HURT_ABILITY;
        }

        @Override
        public void end() {
            super.end();
            if (getBoulder() != null) {
                getBoulder().explode();
            }
        }
    }

    public static class RunTestGoal extends Goal {

        private final EntitySculptor sculptor;

        RunTestGoal(EntitySculptor sculptor) {
            this.sculptor = sculptor;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            return sculptor.testingPlayer != null && sculptor.testingPlayer.isAlive() && !sculptor.testingPlayer.isRemoved();
        }

        @Override
        public void start() {
            super.start();
            sculptor.testing = true;
            sculptor.sendAbilityMessage(START_TEST);
        }

        @Override
        public void tick() {
            super.tick();
            if (sculptor.testingPlayer == null) {
                sculptor.sendAbilityMessage(FAIL_TEST);
                sculptor.prevPlayerPosition = Optional.empty();
                sculptor.prevPlayerVelY = Optional.empty();
            }
            else if (sculptor.testing && sculptor.getActiveAbilityType() != FAIL_TEST && sculptor.getActiveAbilityType() != PASS_TEST) {
                sculptor.checkIfPlayerCheats();
            }

            if (sculptor.getTestTimePassed() > sculptor.getMaxTestTime()) {
                sculptor.sendAbilityMessage(FAIL_TEST);
            }
        }

        @Override
        public void stop() {
            super.stop();
            sculptor.setTestingPlayer(null);
            sculptor.testing = false;
        }
    }

    public static class GuardBehaviorGoal extends Goal {
        private final EntitySculptor sculptor;
        protected final Predicate<Projectile> guardTargetSelector;

        private static final float GUARD_DISTANCE = 8;

        public GuardBehaviorGoal(EntitySculptor sculptor) {
            this.sculptor = sculptor;

            this.guardTargetSelector = target -> {
                Vec3 aActualMotion = new Vec3(target.getX() - target.xo, target.getY() - target.yo, target.getZ() - target.zo);
                if (aActualMotion.length() < 0.1 || target.tickCount < 0) {
                    return false;
                }
                if (aActualMotion.length() * 9 < target.position().distanceTo(sculptor.position())) return false;
                if (!sculptor.getSensing().hasLineOfSight(target)) return false;
                float dot = (float) target.getDeltaMovement().normalize().dot(sculptor.position().subtract(target.position()).normalize());
                return !(dot < 0.8);
            };
        }

        @Override
        public boolean canUse() {
            sculptor.guardProjectileTarget = this.getMostMovingTowardsMeEntity(Projectile.class, this.guardTargetSelector, this.sculptor, this.sculptor.getBoundingBox().inflate(GUARD_DISTANCE, GUARD_DISTANCE, GUARD_DISTANCE));
            return sculptor.guardProjectileTarget != null;
        }

        @Override
        public void start() {
            super.start();
            if (sculptor.guardProjectileTarget != null) {
                AbilityHandler.INSTANCE.sendAbilityMessage(sculptor, GUARD_ABILITY);
            }
        }

        @Override
        public boolean canContinueToUse() {
            return sculptor.getActiveAbilityType() == GUARD_ABILITY;
        }

        @Override
        public void stop() {
            super.stop();
            AbilityHandler.INSTANCE.sendInterruptAbilityMessage(sculptor, GUARD_ABILITY);
        }

        @Nullable
        private <T extends Projectile> T getMostMovingTowardsMeEntity(Class<? extends T> entityClazz, Predicate<? super T> predicate, LivingEntity entity, AABB p_225318_10_) {
            return this.getMostMovingTowardsMeEntityFromList(entity.level().getEntitiesOfClass(entityClazz, p_225318_10_, predicate), entity);
        }

        private <T extends Projectile> T getMostMovingTowardsMeEntityFromList(List<? extends T> entities, LivingEntity target) {
            double d0 = -2.0D;
            T t = null;

            for(T t1 : entities) {
                double d1 = t1.getDeltaMovement().normalize().dot(target.position().subtract(t1.position()).normalize());
                if (d1 > d0) {
                    d0 = d1;
                    t = t1;
                }
            }

            return t;
        }
    }

    public static class CombatBehaviorGoal extends Goal {
        private final EntitySculptor sculptor;

        public CombatBehaviorGoal(EntitySculptor sculptor) {
            this.sculptor = sculptor;
            this.setFlags(EnumSet.of(Goal.Flag.MOVE, Flag.LOOK));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = sculptor.getTarget();
            return target != null && target.isAlive();
        }

        @Override
        public boolean canContinueToUse() {
            return super.canContinueToUse() || sculptor.getActiveAbilityType() == ATTACK_ABILITY || sculptor.getActiveAbilityType() == GUARD_ABILITY;
        }

        @Override
        public void start() {
            super.start();
            sculptor.setFighting(true);
            if (sculptor.getPillar() != null && !sculptor.getPillar().isRemoved() && sculptor.getPillar().getHeight() < TEST_HEIGHT) {
                sculptor.getPillar().startRising();
            }
            else {
                sculptor.sendAbilityMessage(START_TEST);
            }
        }

        @Override
        public void tick() {
            super.tick();
            if (sculptor.getActiveAbility() == null) {
                AbilityHandler.INSTANCE.sendAbilityMessage(sculptor, ATTACK_ABILITY);
            }
            if (sculptor.boulders.isEmpty() && sculptor.getActiveAbilityType() != START_TEST) {
                StartTestAbility.placeStartingBoulders(sculptor);
            }

            if (sculptor.getTarget() != null && sculptor.getActiveAbilityType() != GUARD_ABILITY) {
                sculptor.getLookControl().setLookAt(sculptor.getTarget(), 30f, 30f);
            }
        }

        @Override
        public void stop() {
            super.stop();
            sculptor.setFighting(false);
            sculptor.sendAbilityMessage(FAIL_TEST);
        }
    }
}
