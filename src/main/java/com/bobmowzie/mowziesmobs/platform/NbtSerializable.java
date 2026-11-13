package com.bobmowzie.mowziesmobs.platform;

import com.mojang.serialization.Codec;
import net.minecraft.nbt.CompoundTag;

import java.util.function.Supplier;

public interface NbtSerializable {
    CompoundTag serializeNBT();

    void deserializeNBT(CompoundTag tag);

    static <T extends NbtSerializable> Codec<T> codec(Supplier<T> factory) {
        return CompoundTag.CODEC.xmap(tag -> {
            T data = factory.get();
            data.deserializeNBT(tag);
            return data;
        }, NbtSerializable::serializeNBT);
    }
}
