package com.bobmowzie.mowziesmobs.server.entity.effects.geomancy;

import net.minecraft.world.damagesource.DamageSource;
import com.bobmowzie.mowziesmobs.platform.MMDataSerializers;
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
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;
import java.util.UUID;

public class EntityPillarPiece extends Entity {

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
    private static final EntityDataAccessor<Optional<UUID>> PILLAR = SynchedEntityData.defineId(EntityPillarPiece.class, MMDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Integer> TIER = SynchedEntityData.defineId(EntityPillarPiece.class, EntityDataSerializers.INT);

    private EntityPillar pillar;

    public EntityPillarPiece(EntityType<?> type, Level level) {
        super(type, level);
    }

    public EntityPillarPiece(EntityType<?> type, Level level, EntityPillar pillar, Vec3 position) {
        super(type, level);
        this.pillar = pillar;
        setTier(pillar.getTier());
        this.absSnapTo(position.x, position.y, position.z);
    }

    @Override
    public boolean canBeCollidedWith(Entity other) {
        return true;
    }

    @Override
    public boolean canCollideWith(Entity entity) {
        if (entity instanceof EntityPillar || entity instanceof EntityPillarPiece) return false;
        return super.canCollideWith(entity);
    }

    @Override
    public void tick() {
        if (!level().isClientSide()) {
            if (pillar == null) {
                pillar = getPillar();
                if (pillar == null) {
                    remove(RemovalReason.DISCARDED);
                    return;
                }
            }
            if (pillar.isRemoved()) {
                remove(RemovalReason.DISCARDED);
                return;
            }
            if (pillar.isFalling() && pillar.getHeight() + pillar.getY() < getY() + 1) {
                remove(RemovalReason.DISCARDED);
                return;
            }
            setTier(pillar.getTier());
        }

        super.tick();
        setBoundingBox(makeBoundingBox());
    }

    @Override
    protected AABB makeBoundingBox(Vec3 pos) {
        float f = EntityPillar.SIZE_MAP.get(getTier()) / 2.0F;
        return new AABB(pos.x - (double)f, pos.y, pos.z - (double)f, pos.x + (double)f, pos.y + 1, pos.z + (double)f);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(PILLAR, Optional.empty());
        builder.define(TIER, 0);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput compound) {
        if (compound != null) {
            setPillarUUID(compound.read("pillar", UUIDUtil.CODEC).orElse(null));
        }
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput compound) {
        if (pillar != null) compound.store("pillar", UUIDUtil.CODEC, pillar.getUUID());
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public PushReaction getPistonPushReaction() {
        return PushReaction.IMMOVEABLE;
    }

    @Override
    public boolean ignoreExplosion(Explosion explosion) {
        return true;
    }

    public Optional<UUID> getPillarUUID() {
        return getEntityData().get(PILLAR);
    }

    public void setPillarUUID(UUID uuid) {
        getEntityData().set(PILLAR, Optional.of(uuid));
    }

    public EntityPillar getPillar() {
        Optional<UUID> uuid = getPillarUUID();
        if (uuid.isPresent() && !level().isClientSide()) {
            return (EntityPillar) ((ServerLevel) level()).getEntity(uuid.get());
        }
        return null;
    }

    public EntityGeomancyBase.GeomancyTier getTier() {
        return EntityGeomancyBase.GeomancyTier.values()[entityData.get(TIER)];
    }

    public void setTier(EntityGeomancyBase.GeomancyTier size) {
        entityData.set(TIER, size.ordinal());
    }
}
