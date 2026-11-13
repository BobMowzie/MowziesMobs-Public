package com.bobmowzie.mowziesmobs.platform.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ServerLevelAccessor;

public abstract class MobSpawnEvent extends Event {
    public static class SpawnPlacementCheck extends MobSpawnEvent {
        public enum Result { SUCCEED, DEFAULT, FAIL }

        private final EntityType<?> entityType;
        private final ServerLevelAccessor level;
        private final EntitySpawnReason spawnReason;
        private final BlockPos pos;
        private Result result = Result.DEFAULT;

        public SpawnPlacementCheck(EntityType<?> entityType, ServerLevelAccessor level, EntitySpawnReason spawnReason, BlockPos pos) {
            this.entityType = entityType;
            this.level = level;
            this.spawnReason = spawnReason;
            this.pos = pos;
        }

        public EntityType<?> getEntityType() {
            return entityType;
        }

        public ServerLevelAccessor getLevel() {
            return level;
        }

        public EntitySpawnReason getSpawnType() {
            return spawnReason;
        }

        public BlockPos getPos() {
            return pos;
        }

        public Result getResult() {
            return result;
        }

        public void setResult(Result result) {
            this.result = result;
        }
    }
}
