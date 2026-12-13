package com.bobmowzie.mowziesmobs.mixin;

import com.bobmowzie.mowziesmobs.platform.entity.IEntityWithComplexSpawn;
import com.bobmowzie.mowziesmobs.platform.entity.MessageSpawnData;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
    @Shadow @Final private Entity entity;

    /** After the spawn bundle is sent, so the client already has the entity. */
    @Inject(method = "addPairing", at = @At("TAIL"))
    private void mowziesMobs$sendSpawnData(ServerPlayer player, CallbackInfo ci) {
        if (entity instanceof IEntityWithComplexSpawn spawnData) {
            ServerPlayNetworking.send(player, MessageSpawnData.of(entity, spawnData));
        }
    }
}
