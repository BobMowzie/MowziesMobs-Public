package com.bobmowzie.mowziesmobs.platform;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.syncher.EntityDataSerializer;
import com.bobmowzie.mowziesmobs.MMCommon;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityDataRegistry;

import java.util.Optional;
import java.util.UUID;

/** Entity data serializers vanilla 26.x dropped. */
public final class MMDataSerializers {
    private MMDataSerializers() {}

    public static final EntityDataSerializer<Optional<UUID>> OPTIONAL_UUID = EntityDataSerializer.forValueType(UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional));

    public static final EntityDataSerializer<CompoundTag> COMPOUND_TAG = EntityDataSerializer.forValueType(ByteBufCodecs.COMPOUND_TAG);

    public static void register() {
        FabricEntityDataRegistry.register(MMCommon.resource("optional_uuid"), OPTIONAL_UUID);
        FabricEntityDataRegistry.register(MMCommon.resource("compound_tag"), COMPOUND_TAG);
    }
}
