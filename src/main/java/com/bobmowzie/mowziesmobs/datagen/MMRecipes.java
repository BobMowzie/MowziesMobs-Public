package com.bobmowzie.mowziesmobs.datagen;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.block.BlockHandler;
import com.bobmowzie.mowziesmobs.server.item.ItemHandler;
import net.minecraft.advancements.triggers.Criterion;
import net.minecraft.advancements.triggers.InventoryChangeTrigger;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.core.HolderLookup;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.data.recipes.*;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import com.bobmowzie.mowziesmobs.platform.Tags;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class MMRecipes extends FabricRecipeProvider {
    public MMRecipes(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    protected RecipeProvider createRecipeProvider(HolderLookup.Provider lookup, BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        return new Generator(recipes, advancements);
    }

    @Override
    public String getName() {
        return "Mowzie's Mobs recipes";
    }

    private static ResourceKey<Recipe<?>> key(String path) {
        return ResourceKey.create(Registries.RECIPE, MMCommon.resource(path));
    }

    private static class Generator extends RecipeProvider {
    Generator(BootstrapContext<Recipe<?>> recipes, BootstrapContext<Advancement> advancements) {
        super(recipes, advancements);
    }

    @Override
    public void buildRecipes() {
        // Shaped
        shaped(RecipeCategory.COMBAT, ItemHandler.SPEAR.value())
                .pattern(" F ")
                .pattern("ES ")
                .pattern(" S ")
                .define('F', Items.FLINT)
                .define('S', Tags.Items.RODS_WOODEN)
                .define('E', Tags.Items.FEATHERS)
                .unlockedBy(getHasName(Items.FLINT), has(Items.FLINT))
                .save(output);

        shaped(RecipeCategory.COMBAT, ItemHandler.BLOWGUN.value())
                .pattern(" B ")
                .pattern("SBS")
                .pattern(" B ")
                .define('B', Items.BAMBOO)
                .define('S', Tags.Items.STRINGS)
                .unlockedBy(getHasName(Items.BAMBOO), has(Items.BAMBOO))
                .save(output);

        shaped(RecipeCategory.COMBAT, ItemHandler.DART.value(), 8)
                .pattern("F")
                .pattern("S")
                .pattern("E")
                .define('F', ItemHandler.NAGA_FANG.value())
                .define('S', Tags.Items.RODS_WOODEN)
                .define('E', Tags.Items.FEATHERS)
                .unlockedBy(getHasName(ItemHandler.NAGA_FANG.value()), has(ItemHandler.NAGA_FANG.value()))
                .save(output);

        shaped(RecipeCategory.COMBAT, ItemHandler.NAGA_FANG_DAGGER.value())
                .pattern("F")
                .pattern("I")
                .pattern("S")
                .define('F', ItemHandler.NAGA_FANG.value())
                .define('I', Tags.Items.INGOTS_IRON)
                .define('S', Tags.Items.RODS_WOODEN)
                .unlockedBy(getHasName(ItemHandler.NAGA_FANG.value()), has(ItemHandler.NAGA_FANG.value()))
                .save(output);

        shaped(RecipeCategory.BUILDING_BLOCKS, BlockHandler.PAINTED_ACACIA.value())
                .pattern("S")
                .pattern("S")
                .define('S', BlockHandler.PAINTED_ACACIA_SLAB.value())
                .unlockedBy(getHasName(BlockHandler.PAINTED_ACACIA_SLAB.value()), has(BlockHandler.PAINTED_ACACIA_SLAB.value()))
                .save(output, key("painted_acacia_block_from_slab"));

        shaped(RecipeCategory.BUILDING_BLOCKS, BlockHandler.PAINTED_ACACIA_SLAB.value())
                .pattern("###")
                .define('#', BlockHandler.PAINTED_ACACIA.value())
                .unlockedBy(getHasName(BlockHandler.PAINTED_ACACIA.value()), has(BlockHandler.PAINTED_ACACIA.value()))
                .save(output);

        // Shapeless
        shapeless(RecipeCategory.BUILDING_BLOCKS, Items.JUNGLE_PLANKS, 4)
                .requires(BlockHandler.CLAWED_LOG.value())
                .unlockedBy(getHasName(BlockHandler.CLAWED_LOG.value()), has(BlockHandler.CLAWED_LOG.value()))
                .save(output, key("jungle_planks_from_clawed_log"));

        shapeless(RecipeCategory.BUILDING_BLOCKS, BlockHandler.PAINTED_ACACIA.value(), 4)
                .requires(Items.ACACIA_PLANKS, 4)
                .requires(Items.DYE.yellow())
                .requires(Items.DYE.white())
                .requires(Items.DYE.cyan())
                .unlockedBy("has_painted_acacia_materials", has(
                        BlockHandler.PAINTED_ACACIA.value(),
                        Items.DYE.yellow(),
                        Items.DYE.white(),
                        Items.DYE.cyan())
                )
                .save(output);

        shapeless(RecipeCategory.BUILDING_BLOCKS, BlockHandler.THATCH.value())
                .requires(Ingredient.of(Items.SHORT_GRASS, Items.TALL_GRASS), 9)
                .unlockedBy("has_thatch_material", has(Items.SHORT_GRASS, Items.TALL_GRASS))
                .save(output);

        // Smelting
        SimpleCookingRecipeBuilder
                .smelting(Ingredient.of(BlockHandler.CLAWED_LOG.value()), RecipeCategory.MISC, CookingBookCategory.MISC, Items.CHARCOAL, 0.15f, 200)
                .unlockedBy(getHasName(BlockHandler.CLAWED_LOG.value()), has(BlockHandler.CLAWED_LOG.value()))
                .save(output, key("charcoal"));

        SimpleCookingRecipeBuilder
                .smelting(Ingredient.of(ItemHandler.CAPTURED_GROTTOL.value()), RecipeCategory.MISC, CookingBookCategory.MISC, Items.DIAMOND, 1, 200)
                .unlockedBy(getHasName(ItemHandler.CAPTURED_GROTTOL.value()), has(ItemHandler.CAPTURED_GROTTOL.value()))
                .save(output, key("grottol_smelt"));

        // Blasting
        SimpleCookingRecipeBuilder
                .blasting(Ingredient.of(ItemHandler.CAPTURED_GROTTOL.value()), RecipeCategory.MISC, CookingBookCategory.MISC, Items.DIAMOND, 1, 200)
                .unlockedBy(getHasName(ItemHandler.CAPTURED_GROTTOL.value()), has(ItemHandler.CAPTURED_GROTTOL.value()))
                .save(output, key("grottol_blast"));
    }

    protected @NotNull Criterion<InventoryChangeTrigger.TriggerInstance> has(ItemLike... items) {
        return InventoryChangeTrigger.TriggerInstance.hasItems(ItemPredicate.Builder.item().of(BuiltInRegistries.ITEM, items));
    }
    }
}
