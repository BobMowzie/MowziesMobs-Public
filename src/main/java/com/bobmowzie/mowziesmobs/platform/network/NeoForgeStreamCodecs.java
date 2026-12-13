package com.bobmowzie.mowziesmobs.platform.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Vanilla {@code StreamCodec.composite} covers NeoForge's larger arities since 26.x. */
public final class NeoForgeStreamCodecs {
    private NeoForgeStreamCodecs() {
    }

    public static <E extends Enum<E>> StreamCodec<ByteBuf, E> enumCodec(Class<E> enumClass) {
        E[] values = enumClass.getEnumConstants();
        return ByteBufCodecs.idMapper(i -> values[i], Enum::ordinal);
    }
}
