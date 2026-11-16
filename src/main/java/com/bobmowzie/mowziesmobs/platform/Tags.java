package com.bobmowzie.mowziesmobs.platform;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;

/** NeoForge {@code Tags} names for the shared {@code c:} convention tags, which Fabric API populates. */
public final class Tags {
    private Tags() {}

    private static <T> TagKey<T> c(ResourceKey<? extends Registry<T>> registry, String path) {
        return TagKey.create(registry, Identifier.fromNamespaceAndPath("c", path));
    }

    public static final class Biomes {
        private static TagKey<Biome> tag(String path) { return c(Registries.BIOME, path); }
        public static final TagKey<Biome> IS_BEACH = tag("is_beach");
        public static final TagKey<Biome> IS_FOREST = tag("is_forest");
        public static final TagKey<Biome> IS_JUNGLE = tag("is_jungle");
        public static final TagKey<Biome> IS_MOUNTAIN = tag("is_mountain");
        public static final TagKey<Biome> IS_MOUNTAIN_PEAK = tag("is_mountain/peak");
        public static final TagKey<Biome> IS_MUSHROOM = tag("is_mushroom");
        public static final TagKey<Biome> IS_OCEAN = tag("is_ocean");
        public static final TagKey<Biome> IS_OVERWORLD = tag("is_overworld");
        public static final TagKey<Biome> IS_RIVER = tag("is_river");
        public static final TagKey<Biome> IS_SAVANNA = tag("is_savanna");
        public static final TagKey<Biome> IS_SNOWY = tag("is_snowy");
        public static final TagKey<Biome> IS_TAIGA = tag("is_taiga");
    }

    public static final class Blocks {
        private static TagKey<Block> tag(String path) { return c(Registries.BLOCK, path); }
        public static final TagKey<Block> COBBLESTONES = tag("cobblestones");
        public static final TagKey<Block> CONCRETES = tag("concretes");
        public static final TagKey<Block> END_STONES = tag("end_stones");
        public static final TagKey<Block> GLAZED_TERRACOTTAS = tag("glazed_terracottas");
        public static final TagKey<Block> GRAVELS = tag("gravels");
        public static final TagKey<Block> NETHERRACKS = tag("netherracks");
        public static final TagKey<Block> OBSIDIANS = tag("obsidians");
        public static final TagKey<Block> ORES = tag("ores");
        public static final TagKey<Block> ORES_IN_GROUND_DEEPSLATE = tag("ores_in_ground/deepslate");
        public static final TagKey<Block> ORES_IN_GROUND_NETHERRACK = tag("ores_in_ground/netherrack");
        public static final TagKey<Block> ORES_IN_GROUND_STONE = tag("ores_in_ground/stone");
        public static final TagKey<Block> SANDS = tag("sands");
        public static final TagKey<Block> SANDS_COLORLESS = tag("sands/colorless");
        public static final TagKey<Block> SANDS_RED = tag("sands/red");
        public static final TagKey<Block> SANDSTONE_BLOCKS = tag("sandstone/blocks");
        public static final TagKey<Block> SANDSTONE_SLABS = tag("sandstone/slabs");
        public static final TagKey<Block> STONES = tag("stones");
    }

    public static final class EntityTypes {
        private static TagKey<EntityType<?>> tag(String path) { return c(Registries.ENTITY_TYPE, path); }
        public static final TagKey<EntityType<?>> BOSSES = tag("bosses");
        public static final TagKey<EntityType<?>> CAPTURING_NOT_SUPPORTED = tag("capturing_not_supported");
        public static final TagKey<EntityType<?>> TELEPORTING_NOT_SUPPORTED = tag("teleporting_not_supported");
    }

    public static final class Items {
        private static TagKey<Item> tag(String path) { return c(Registries.ITEM, path); }
        public static final TagKey<Item> FEATHERS = tag("feathers");
        public static final TagKey<Item> FOODS_COOKED_MEAT = tag("foods/cooked_meat");
        public static final TagKey<Item> FOODS_RAW_MEAT = tag("foods/raw_meat");
        public static final TagKey<Item> INGOTS_IRON = tag("ingots/iron");
        public static final TagKey<Item> MUSIC_DISCS = tag("music_discs");
        public static final TagKey<Item> RODS_WOODEN = tag("rods/wooden");
        public static final TagKey<Item> SEEDS = tag("seeds");
        public static final TagKey<Item> SLIME_BALLS = tag("slime_balls");
        public static final TagKey<Item> STRINGS = tag("strings");
        public static final TagKey<Item> TOOLS_SPEAR = tag("tools/spear");
    }
}
