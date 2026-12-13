package com.bobmowzie.mowziesmobs.server.capability;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.platform.NbtSerializable;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public final class DataHandler {
    public static final AttachmentType<FrozenData> FROZEN_DATA = persistent("frozen_data", FrozenData::new);
    public static final AttachmentType<LivingData> LIVING_DATA = persistent("living_data", LivingData::new);
    public static final AttachmentType<PlayerData> PLAYER_DATA = persistent("player_data", PlayerData::new);
    public static final AttachmentType<AbilityData> ABILITY_DATA = persistent("ability_data", AbilityData::new);

    private static <T extends NbtSerializable> AttachmentType<T> persistent(String name, Supplier<T> factory) {
        return AttachmentRegistry.<T>builder()
                .persistent(NbtSerializable.codec(factory))
                .initializer(factory)
                .buildAndRegister(MMCommon.resource(name));
    }

    /** Forces class init so attachment types register during mod init. */
    public static void init() {
    }

    // Single point of usage in case additional checks are needed etc.
    public static <T> @NotNull T getData(@NotNull Entity entity, @NotNull AttachmentType<T> type) {
        if (PLAYER_DATA.equals(type) && !(entity instanceof Player)) {
            // It's basically choosing between checking which entity gets passed into here vs. having a null check for every call of this method
            throw new IllegalArgumentException("Cannot fetch player data for non-player entity of type [" + entity.getType() + "]");
        }

        return entity.getAttachedOrCreate(type);
    }
}
