package com.bobmowzie.mowziesmobs.mixin;

import com.bobmowzie.mowziesmobs.platform.event.MMEvents;
import com.bobmowzie.mowziesmobs.platform.event.MobSpawnEvent;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.ServerLevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SpawnPlacements.class)
public abstract class SpawnPlacementsMixin {
    @ModifyReturnValue(method = "checkSpawnRules", at = @At("RETURN"))
    private static <T extends Entity> boolean mowziesMobs$onSpawnPlacementCheck(boolean allowed, EntityType<T> type, ServerLevelAccessor level, EntitySpawnReason reason, BlockPos pos, RandomSource random) {
        MobSpawnEvent.SpawnPlacementCheck event = MMEvents.SPAWN_PLACEMENT_CHECK.post(new MobSpawnEvent.SpawnPlacementCheck(type, level, reason, pos));
        return switch (event.getResult()) {
            case SUCCEED -> true;
            case FAIL -> false;
            case DEFAULT -> allowed;
        };
    }
}
