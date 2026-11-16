package com.bobmowzie.mowziesmobs.server.loot;

import net.minecraft.core.registries.BuiltInRegistries;
import com.bobmowzie.mowziesmobs.MMCommon;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.storage.loot.LootTable;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import com.bobmowzie.mowziesmobs.platform.DeferredHolder;
import com.bobmowzie.mowziesmobs.platform.DeferredRegister;

public class LootTableHandler {
    // Mob drops
    public static final ResourceKey<LootTable> FERROUS_WROUGHTNAUT = register("entities/ferrous_wroughtnaut");
    public static final ResourceKey<LootTable> LANTERN = register("entities/lantern");
    public static final ResourceKey<LootTable> NAGA = register("entities/naga");
    public static final ResourceKey<LootTable> FOLIAATH = register("entities/foliaath");
    public static final ResourceKey<LootTable> GROTTOL = register("entities/grottol");
    public static final ResourceKey<LootTable> FROSTMAW = register("entities/frostmaw");
    public static final ResourceKey<LootTable> UMVUTHANA_FURY = register("entities/umvuthana_fury");
    public static final ResourceKey<LootTable> UMVUTHANA_MISERY = register("entities/umvuthana_misery");
    public static final ResourceKey<LootTable> UMVUTHANA_BLISS = register("entities/umvuthana_bliss");
    public static final ResourceKey<LootTable> UMVUTHANA_RAGE = register("entities/umvuthana_rage");
    public static final ResourceKey<LootTable> UMVUTHANA_FEAR = register("entities/umvuthana_fear");
    public static final ResourceKey<LootTable> UMVUTHANA_FAITH = register("entities/umvuthana_faith");
    public static final ResourceKey<LootTable> UMVUTHI = register("entities/umvuthi");
    public static final ResourceKey<LootTable> UMVUTHANA_GROVE_CHEST = register("chests/umvuthana_grove_chest");
    public static final ResourceKey<LootTable> MONASTERY_CHEST = register("chests/monastery_chest");
    public static final ResourceKey<LootTable> SCULPTOR = register("entities/sculptor");
    public static final ResourceKey<LootTable> SCULPTOR_TEST = register("entities/sculptor_test");
    public static final ResourceKey<LootTable> BLUFF = register("entities/bluff");
    public static final ResourceKey<LootTable> ELOKOSA = register("entities/elokosa");

    public static final DeferredRegister<MapCodec<? extends LootItemFunction>> LOOT_FUNCTION_TYPE_REG = DeferredRegister.create(BuiltInRegistries.LOOT_FUNCTION_TYPE, MMCommon.MODID);
    public static final DeferredRegister<MapCodec<? extends LootItemCondition>> LOOT_CONDITION_TYPE_REG = DeferredRegister.create(BuiltInRegistries.LOOT_CONDITION_TYPE, MMCommon.MODID);

    public static DeferredHolder<MapCodec<? extends LootItemFunction>, MapCodec<LootFunctionGrottolDeathType>> GROTTOL_DEATH_TYPE = LOOT_FUNCTION_TYPE_REG.register("grottol_death_type", () -> LootFunctionGrottolDeathType.CODEC);
    public static DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<LootConditionFrostmawHasCrystal>> FROSTMAW_HAS_CRYSTAL = LOOT_CONDITION_TYPE_REG.register("has_crystal", () -> LootConditionFrostmawHasCrystal.CODEC);
    public static DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<LootConditionElokosaNightForm>> ELOKOSA_NIGHT_FORM = LOOT_CONDITION_TYPE_REG.register("night_form", () -> LootConditionElokosaNightForm.CODEC);
    public static DeferredHolder<MapCodec<? extends LootItemCondition>, MapCodec<LootConditionMoonPhase>> MOON_PHASE = LOOT_CONDITION_TYPE_REG.register("moon_phase", () -> LootConditionMoonPhase.CODEC);

    private static ResourceKey<LootTable> register(String id) {
        return ResourceKey.create(Registries.LOOT_TABLE, Identifier.fromNamespaceAndPath(MMCommon.MODID, id));
    }
}
