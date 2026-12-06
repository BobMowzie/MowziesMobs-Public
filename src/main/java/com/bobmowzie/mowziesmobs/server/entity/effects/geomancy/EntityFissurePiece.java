package com.bobmowzie.mowziesmobs.server.entity.effects.geomancy;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.UUIDUtil;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import org.jetbrains.annotations.Nullable;
import java.util.UUID;

public class EntityFissurePiece extends Entity {

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
    public static final float PIECE_SIZE = 2f;
    private static final EntityDataAccessor<Integer> GROW_TICK = SynchedEntityData.defineId(EntityFissurePiece.class, EntityDataSerializers.INT);

    @Nullable
    private EntityFissure owner;
    @Nullable
    private UUID ownerUUID;

    public EntityFissurePiece(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    public void tick() {
        super.tick();
        if (!level().isClientSide()) {
            if (getOwner() == null || getOwner().isRemoved()) {
                discard();
            }
        }

        if (!level().isClientSide() && getGrowTick() < EntityFissure.TICKS_PER_PIECE && owner != null && owner.isTravelling()) {
            getEntityData().set(GROW_TICK, getGrowTick() + 1);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(GROW_TICK, 0);
    }

    public void setOwner(@Nullable EntityFissure owner) {
        this.owner = owner;
        this.ownerUUID = owner == null ? null : owner.getUUID();
    }

    @Nullable
    public EntityFissure getOwner() {
        if (this.owner == null && this.ownerUUID != null && this.level() instanceof ServerLevel) {
            Entity entity = ((ServerLevel)this.level()).getEntity(this.ownerUUID);
            if (entity instanceof EntityFissure) {
                this.owner = (EntityFissure)entity;
            }
        }

        return this.owner;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {
        if (compound.read("Owner", UUIDUtil.CODEC).isPresent()) {
            this.ownerUUID = compound.read("Owner", UUIDUtil.CODEC).orElse(null);
        }
        getEntityData().set(GROW_TICK, compound.getIntOr("growTick", 0));

    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {
        if (this.ownerUUID != null) {
            compound.store("Owner", UUIDUtil.CODEC, this.ownerUUID);
        }
        compound.putInt("growTick", getGrowTick());
    }

    public int getGrowTick() {
        return getEntityData().get(GROW_TICK);
    }
}
