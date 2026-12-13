package com.bobmowzie.mowziesmobs.platform;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Stand-in for NeoForge's DeferredRegister so upstream registration code ports unchanged.
 * Entries are queued and registered in declaration order when {@link #register()} runs,
 * which must happen during mod initialization while vanilla registries are still unfrozen.
 */
public final class DeferredRegister<R> {
    private static ResourceKey<?> registeringKey;

    private final Registry<R> registry;
    private final String namespace;
    private final List<Entry<R, ? extends R>> entries = new ArrayList<>();
    private boolean registered;

    private DeferredRegister(Registry<R> registry, String namespace) {
        this.registry = registry;
        this.namespace = namespace;
    }

    public static <R> DeferredRegister<R> create(Registry<R> registry, String namespace) {
        return new DeferredRegister<>(registry, namespace);
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Supplier<? extends T> factory) {
        return register(name, id -> factory.get());
    }

    public <T extends R> DeferredHolder<R, T> register(String name, Function<Identifier, ? extends T> factory) {
        if (registered) {
            throw new IllegalStateException("Cannot add " + name + " after " + registry.key().identifier() + " was registered");
        }
        ResourceKey<R> key = ResourceKey.create(registry.key(), Identifier.fromNamespaceAndPath(namespace, name));
        DeferredHolder<R, T> holder = new DeferredHolder<>(registry, key);
        entries.add(new Entry<>(holder, factory));
        return holder;
    }

    public void register() {
        if (registered) {
            throw new IllegalStateException(registry.key().identifier() + " registered twice");
        }
        registered = true;
        for (Entry<R, ? extends R> entry : entries) {
            entry.registerInto(registry);
        }
    }

    /** Key of the entry whose factory is running, so 26.x Properties can take their id without upstream calling setId. */
    public static <T> Optional<ResourceKey<T>> registeringKey(ResourceKey<? extends Registry<T>> registry) {
        if (registeringKey == null || !registeringKey.isFor(registry)) return Optional.empty();
        return Optional.of(ResourceKey.create(registry, registeringKey.identifier()));
    }

    public List<DeferredHolder<R, ? extends R>> getEntries() {
        List<DeferredHolder<R, ? extends R>> holders = new ArrayList<>(entries.size());
        for (Entry<R, ? extends R> entry : entries) {
            holders.add(entry.holder);
        }
        return Collections.unmodifiableList(holders);
    }

    private record Entry<R, T extends R>(DeferredHolder<R, T> holder, Function<Identifier, ? extends T> factory) {
        void registerInto(Registry<R> registry) {
            registeringKey = holder.getKey();
            T value;
            try {
                value = factory.apply(holder.getId());
            } finally {
                registeringKey = null;
            }
            Registry.register(registry, holder.getKey(), value);
            holder.bind(value, registry.wrapAsHolder(value));
        }
    }
}
