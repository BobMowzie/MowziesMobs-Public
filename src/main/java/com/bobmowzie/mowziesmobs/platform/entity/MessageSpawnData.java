package com.bobmowzie.mowziesmobs.platform.entity;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.platform.network.IPayloadContext;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public record MessageSpawnData(int entityId, byte[] data) implements CustomPacketPayload {
    public static final Type<MessageSpawnData> TYPE = new Type<>(Identifier.fromNamespaceAndPath(MMCommon.MODID, "spawn_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSpawnData> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MessageSpawnData::entityId,
            ByteBufCodecs.BYTE_ARRAY, MessageSpawnData::data,
            MessageSpawnData::new
    );

    public static MessageSpawnData of(Entity entity, IEntityWithComplexSpawn spawnData) {
        RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.buffer(), entity.registryAccess());
        try {
            spawnData.writeSpawnData(buffer);
            byte[] bytes = new byte[buffer.readableBytes()];
            buffer.readBytes(bytes);
            return new MessageSpawnData(entity.getId(), bytes);
        } finally {
            buffer.release();
        }
    }

    public static void handleClient(MessageSpawnData packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Level level = MMCommon.PROXY.getClientLevel();
            if (level == null || !(level.getEntity(packet.entityId()) instanceof IEntityWithComplexSpawn spawnData)) return;
            RegistryAccess registries = level.registryAccess();
            RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(packet.data()), registries);
            try {
                spawnData.readSpawnData(buffer);
            } finally {
                buffer.release();
            }
        });
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
