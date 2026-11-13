package com.bobmowzie.mowziesmobs.server.world.feature.structure.jigsaw;

import net.minecraft.core.registries.BuiltInRegistries;
import com.bobmowzie.mowziesmobs.MMCommon;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import com.bobmowzie.mowziesmobs.platform.DeferredHolder;
import com.bobmowzie.mowziesmobs.platform.DeferredRegister;

public class JigsawHandler {
    public static final DeferredRegister<StructurePoolElementType<?>> MM_STRUCTURE_POOLS = DeferredRegister.create(BuiltInRegistries.STRUCTURE_POOL_ELEMENT, MMCommon.MODID);

    public static final DeferredHolder<StructurePoolElementType<?>, StructurePoolElementType<MowziePoolElement>> MOWZIE_ELEMENT = MM_STRUCTURE_POOLS.register("mowzie_element", () -> () -> MowziePoolElement.CODEC);
    public static final DeferredHolder<StructurePoolElementType<?>, StructurePoolElementType<FallbackPoolElement>> FALLBACK_ELEMENT = MM_STRUCTURE_POOLS.register("fallback_element", () -> () -> FallbackPoolElement.CODEC);
}
