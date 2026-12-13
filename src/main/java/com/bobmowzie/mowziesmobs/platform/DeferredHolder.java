package com.bobmowzie.mowziesmobs.platform;

import com.mojang.datafixers.util.Either;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderOwner;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Stream;

/**
 * A registry entry that becomes usable once its {@link DeferredRegister} has registered.
 * Extends {@link Holder.Reference} because 26.x seals {@link Holder}; every method delegates to the registered holder.
 */
public final class DeferredHolder<R, T extends R> extends Holder.Reference<R> implements Supplier<T> {
    private final ResourceKey<R> key;
    private T value;
    private Holder<R> delegate;

    DeferredHolder(HolderOwner<R> owner, ResourceKey<R> key) {
        super(Type.STAND_ALONE, owner, key, null);
        this.key = key;
    }

    void bind(T value, Holder<R> delegate) {
        this.value = value;
        this.delegate = delegate;
    }

    @Override
    public T get() {
        if (value == null) {
            throw new IllegalStateException("Registry entry not registered yet: " + key.identifier());
        }
        return value;
    }

    @Override
    public ResourceKey<R> key() {
        return key;
    }

    public ResourceKey<R> getKey() {
        return key;
    }

    public Identifier getId() {
        return key.identifier();
    }

    private Holder<R> delegate() {
        if (delegate == null) {
            throw new IllegalStateException("Registry entry not registered yet: " + key.identifier());
        }
        return delegate;
    }

    @Override
    public R value() {
        return get();
    }

    @Override
    public boolean isBound() {
        return delegate != null && delegate.isBound();
    }

    @Override
    public boolean areComponentsBound() {
        return delegate().areComponentsBound();
    }

    @Override
    public boolean is(Identifier id) {
        return key.identifier().equals(id);
    }

    @Override
    public boolean is(ResourceKey<R> otherKey) {
        return key.equals(otherKey);
    }

    @Override
    public boolean is(Predicate<ResourceKey<R>> predicate) {
        return predicate.test(key);
    }

    @Override
    public boolean is(TagKey<R> tag) {
        return delegate().is(tag);
    }

    @Override
    public boolean is(Holder<R> other) {
        return delegate().is(other);
    }

    @Override
    public Stream<TagKey<R>> tags() {
        return delegate().tags();
    }

    @Override
    public DataComponentMap components() {
        return delegate().components();
    }

    @Override
    public Either<ResourceKey<R>, R> unwrap() {
        return Either.left(key);
    }

    @Override
    public Optional<ResourceKey<R>> unwrapKey() {
        return Optional.of(key);
    }

    @Override
    public Kind kind() {
        return Kind.REFERENCE;
    }

    @Override
    public boolean canSerializeIn(HolderOwner<R> owner) {
        return delegate().canSerializeIn(owner);
    }

    @Override
    public boolean equals(Object other) {
        return this == other || other instanceof Holder<?> holder && holder.unwrapKey().map(key::equals).orElse(false);
    }

    @Override
    public int hashCode() {
        return key.hashCode();
    }

    @Override
    public String toString() {
        return "DeferredHolder{" + key + "}";
    }
}
