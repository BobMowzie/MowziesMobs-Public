package com.bobmowzie.mowziesmobs.server.entity.effects;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.server.level.ServerLevel;
import java.util.Optional;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public class EntityFallingBlock extends Entity {

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
    public static float GRAVITY = 0.1f;
    public double prevMotionX, prevMotionY, prevMotionZ;

    private static final EntityDataAccessor<BlockState> BLOCK_STATE = SynchedEntityData.defineId(EntityFallingBlock.class, EntityDataSerializers.BLOCK_STATE);
    private static final EntityDataAccessor<Integer> DURATION = SynchedEntityData.defineId(EntityFallingBlock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TICKS_EXISTED = SynchedEntityData.defineId(EntityFallingBlock.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<String> MODE = SynchedEntityData.defineId(EntityFallingBlock.class, EntityDataSerializers.STRING);
    private static final EntityDataAccessor<Float> ANIM_V_Y = SynchedEntityData.defineId(EntityFallingBlock.class, EntityDataSerializers.FLOAT);

    public enum EnumFallingBlockMode {
        MOBILE,
        POPUP_ANIM
    }

    public float animY = 0;
    public float prevAnimY = 0;

    public EntityFallingBlock(EntityType<?> entityTypeIn, Level worldIn) {
        super(entityTypeIn, worldIn);
        setBlock(Blocks.DIRT.defaultBlockState());
        setDuration(70);
    }

    public EntityFallingBlock(EntityType<?> entityTypeIn, Level worldIn, int duration, BlockState blockState) {
        super(entityTypeIn, worldIn);
        setBlock(blockState);
        setDuration(duration);
    }

    public EntityFallingBlock(EntityType<?> entityTypeIn, Level worldIn, BlockState blockState, float vy) {
        super(entityTypeIn, worldIn);
        setBlock(blockState);
        setMode(EnumFallingBlockMode.POPUP_ANIM);
        setAnimVY(vy);
    }

    // NeoForge called this on level add; Fabric has no per-entity hook, so tick() runs it once.
    private void onAddedToLevel() {
        if (getDeltaMovement().x() > 0 || getDeltaMovement().z() > 0) setYRot((float) ((180f/Math.PI) * Math.atan2(getDeltaMovement().x(), getDeltaMovement().z())));
        setXRot(getXRot() + random.nextFloat() * 360);
    }

    @Override
    public void tick() {
        if (tickCount == 0) onAddedToLevel();
        if (getMode() == EnumFallingBlockMode.POPUP_ANIM) {
            setDeltaMovement(0, 0, 0);
        }
        prevMotionX = getDeltaMovement().x;
        prevMotionY = getDeltaMovement().y;
        prevMotionZ = getDeltaMovement().z;
        super.tick();
        if (getMode() == EnumFallingBlockMode.MOBILE) {
            setDeltaMovement(getDeltaMovement().subtract(0, GRAVITY, 0));
            if (onGround()) setDeltaMovement(getDeltaMovement().scale(0.7));
            else setXRot(getXRot() + 15);
            this.move(MoverType.SELF, this.getDeltaMovement());

            if (tickCount > getDuration()) discard() ;
        }
        else {
            float animVY = getAnimVY();
            prevAnimY = animY;
            animY += animVY;
            setAnimVY(animVY - GRAVITY);
            if (animY < -0.5) discard() ;
        }
    }

    @Override
    protected void defineSynchedData(@NotNull SynchedEntityData.Builder builder) {
        builder.define(BLOCK_STATE, Blocks.DIRT.defaultBlockState());
        builder.define(DURATION, 70);
        builder.define(TICKS_EXISTED, 0);
        builder.define(MODE, EnumFallingBlockMode.MOBILE.toString());
        builder.define(ANIM_V_Y, 1f);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {
        Optional<BlockState> blockStateCompound = compound.read("block", BlockState.CODEC);
        if (blockStateCompound.isPresent()) {
            BlockState blockState = blockStateCompound.get();
            setBlock(blockState);
        }
        setDuration(compound.getIntOr("duration", 0));
        tickCount = compound.getIntOr("ticksExisted", 0);
        getEntityData().set(MODE, compound.getStringOr("mode", ""));
        setAnimVY(compound.getFloatOr("vy", 0.0F));

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {
        BlockState blockState = getBlock();
        if (blockState != null) compound.store("block", BlockState.CODEC, blockState);
        compound.putInt("duration", getDuration());
        compound.putInt("ticksExisted", tickCount);
        compound.putString("mode", getEntityData().get(MODE));
        compound.putFloat("vy", getEntityData().get(ANIM_V_Y));
    }

    public BlockState getBlock() {
        return getEntityData().get(BLOCK_STATE);
    }

    public void setBlock(BlockState block) {
        getEntityData().set(BLOCK_STATE, block);
    }

    public int getDuration() {
        return getEntityData().get(DURATION);
    }

    public void setDuration(int duration) {
        getEntityData().set(DURATION, duration);
    }

    public int getTicksExisted() {
        return getEntityData().get(TICKS_EXISTED);
    }

    public void setTicksExisted(int ticksExisted) {
        getEntityData().set(TICKS_EXISTED, ticksExisted);
    }

    public EnumFallingBlockMode getMode() {
        String mode = getEntityData().get(MODE);
        if (mode.isEmpty()) return EnumFallingBlockMode.MOBILE;
        return EnumFallingBlockMode.valueOf(getEntityData().get(MODE));
    }

    private void setMode(EnumFallingBlockMode mode) {
        getEntityData().set(MODE, mode.toString());
    }

    public float getAnimVY() {
        return getEntityData().get(ANIM_V_Y);
    }

    private void setAnimVY(float vy) {
        getEntityData().set(ANIM_V_Y, vy);
    }
}
