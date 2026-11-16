package com.bobmowzie.mowziesmobs.platform;

import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.network.syncher.EntityDataSerializers;

import java.util.Optional;
import java.util.UUID;

/** Entity data serializers vanilla 26.x dropped. Ids depend on registration order, so register once from common init on both sides. */
public final class MMDataSerializers {
    private MMDataSerializers() {}

    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID = EntityDataSerializer.forValueType(UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional));

    public static void register() {
        EntityDataSerializers.registerSerializer(OPTIONAL_UUID);
    }
}
