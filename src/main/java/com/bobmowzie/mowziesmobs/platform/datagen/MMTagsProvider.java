package com.bobmowzie.mowziesmobs.platform.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.data.tags.TagAppender;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import java.util.concurrent.CompletableFuture;

/** 26.x tag appenders only take registry keys; this keeps upstream's {@code tag(key).add(value)} lines. */
public abstract class MMTagsProvider<T> extends FabricTagsProvider<T> {
    private final Registry<T> registry;

    protected MMTagsProvider(FabricPackOutput output, Registry<T> registry, CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, registry.key(), lookupProvider);
        this.registry = registry;
    }

    @Override
    protected ValueTagAppender<T> tag(TagKey<T> tag) {
        return new ValueTagAppender<>(super.tag(tag), registry);
    }

    public record ValueTagAppender<T>(TagAppender<T> delegate, Registry<T> registry) implements TagAppender<T> {
        public ValueTagAppender<T> add(T value) {
            return add(registry.getResourceKey(value).orElseThrow(() -> new IllegalStateException("Unregistered tag entry " + value)));
        }

        public ValueTagAppender<T> addOptional(Identifier id) {
            return addOptional(ResourceKey.create(registry.key(), id));
        }

        @Override
        public ValueTagAppender<T> add(ResourceKey<T> key) {
            delegate.add(key);
            return this;
        }

        @Override
        public ValueTagAppender<T> addOptional(ResourceKey<T> key) {
            delegate.addOptional(key);
            return this;
        }

        @Override
        public ValueTagAppender<T> addTag(TagKey<T> tag) {
            delegate.addTag(tag);
            return this;
        }

        @Override
        public ValueTagAppender<T> addOptionalTag(TagKey<T> tag) {
            delegate.addOptionalTag(tag);
            return this;
        }
    }
}
