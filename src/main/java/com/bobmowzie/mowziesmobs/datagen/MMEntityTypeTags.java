package com.bobmowzie.mowziesmobs.datagen;

import com.bobmowzie.mowziesmobs.MMCommon;
import com.bobmowzie.mowziesmobs.server.entity.EntityHandler;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import com.bobmowzie.mowziesmobs.platform.datagen.MMTagsProvider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import com.bobmowzie.mowziesmobs.platform.Tags;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class MMEntityTypeTags extends MMTagsProvider<EntityType<?>> {
    public MMEntityTypeTags(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> provider) {
        super(output, BuiltInRegistries.ENTITY_TYPE, provider);
    }

    @Override
    protected void addTags(@NotNull HolderLookup.Provider provider) {
        addToVanillaTags();
        addToCommonTags();

        tag(key("umvuthana"))
                .add(EntityHandler.UMVUTHI.value())
                .add(EntityHandler.UMVUTHANA_MINION.value())
                .add(EntityHandler.UMVUTHANA_RAPTOR.value())
                .add(EntityHandler.UMVUTHANA_CRANE.value())
                .add(EntityHandler.UMVUTHANA_FOLLOWER_TO_RAPTOR.value())
                .add(EntityHandler.UMVUTHANA_CRANE_TO_PLAYER.value())
                .add(EntityHandler.UMVUTHANA_FOLLOWER_TO_PLAYER.value());

        tag(key("umvuthana_umvuthi_aligned"))
                .add(EntityHandler.UMVUTHI.value())
                .add(EntityHandler.UMVUTHANA_MINION.value())
                .add(EntityHandler.UMVUTHANA_RAPTOR.value())
                .add(EntityHandler.UMVUTHANA_CRANE.value())
                .add(EntityHandler.UMVUTHANA_FOLLOWER_TO_RAPTOR.value());
    }

    private void addToVanillaTags() {
        tag(EntityTypeTags.CAN_BREATHE_UNDER_WATER).add(EntityHandler.GROTTOL.get());
        tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES).add(EntityHandler.FROSTMAW.get());
        tag(EntityTypeTags.FREEZE_IMMUNE_ENTITY_TYPES).add(EntityHandler.FROSTMAW.get());
        tag(EntityTypeTags.IMPACT_PROJECTILES)
                .add(EntityHandler.DART.get())
                .add(EntityHandler.BOULDER_PROJECTILE.get())
                .add(EntityHandler.POISON_BALL.get());
    }

    private void addToCommonTags() {
        tag(Tags.EntityTypes.BOSSES)
                .add(EntityHandler.FROSTMAW.get())
                .add(EntityHandler.WROUGHTNAUT.get())
                .add(EntityHandler.UMVUTHI.get())
                .add(EntityHandler.SCULPTOR.get());
        tag(Tags.EntityTypes.CAPTURING_NOT_SUPPORTED)
                .add(EntityHandler.FROSTMAW.get())
                .add(EntityHandler.WROUGHTNAUT.get())
                .add(EntityHandler.UMVUTHI.get())
                .add(EntityHandler.SCULPTOR.get());
        tag(Tags.EntityTypes.TELEPORTING_NOT_SUPPORTED)
                .add(EntityHandler.UMVUTHI.get())
                .add(EntityHandler.SCULPTOR.get());
    }

    private static TagKey<EntityType<?>> key(String path) {
        return TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MMCommon.MODID, path));
    }
}
