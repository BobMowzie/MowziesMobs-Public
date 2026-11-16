package com.bobmowzie.mowziesmobs.platform.entity;

import net.minecraft.network.RegistryFriendlyByteBuf;

/** Extra data sent with the spawn packet, delivered by {@link MessageSpawnData} right after the entity is added on the client. */
public interface IEntityWithComplexSpawn {
    void writeSpawnData(RegistryFriendlyByteBuf buffer);

    void readSpawnData(RegistryFriendlyByteBuf buffer);
}
