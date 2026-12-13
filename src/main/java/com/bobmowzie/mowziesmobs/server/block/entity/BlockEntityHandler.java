package com.bobmowzie.mowziesmobs.server.block.entity;

import java.util.Set;

import net.minecraft.core.registries.BuiltInRegistries;
import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.block.BlockHandler;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import com.bobmowzie.mowziesmobs.platform.DeferredHolder;
import com.bobmowzie.mowziesmobs.platform.DeferredRegister;

public final class BlockEntityHandler {

    public static final DeferredRegister<BlockEntityType<?>> REG = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, MMCommon.MODID);

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<GongBlockEntity>> GONG_BLOCK_ENTITY = REG.register("gong_entity", () -> new BlockEntityType<>(GongBlockEntity::new, Set.of(BlockHandler.GONG.get())));
}
