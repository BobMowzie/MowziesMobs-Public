package com.bobmowzie.mowziesmobs.platform.network;

import net.minecraft.world.entity.player.Player;

/** NeoForge's payload handler context, backed by a Fabric receiver context. */
public interface IPayloadContext {
    void enqueueWork(Runnable work);

    Player player();
}
