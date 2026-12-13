package com.bobmowzie.mowziesmobs.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;

public class DataGenerators implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(MMBlockTags::new);
        pack.addProvider(MMItemTags::new);
        pack.addProvider(MMEntityTypeTags::new);
        pack.addProvider(MMBiomeTags::new);
        pack.addProvider(MMRecipes::new);
        pack.addProvider(RegistryDataGenerator::new);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder builder) {
        RegistryDataGenerator.addBootstraps(builder);
    }
}
