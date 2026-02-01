package org.example.current.inmemorystore;

import org.example.inmemorystore.eviction.EvictionPolicy;
import org.example.inmemorystore.eviction.LRUEvictionPolicy;

//keeping this separate from InMemoryKeyValueStore in case we want to have others PersistenceKeyValueStore, etc.
//this can be used there as well
public class InMemoryKeyValueStoreBuilder<K, V> {
    private static final long DEFAULT_CLEANUP_INTERVAL = 5000;
    private static final int DEFAULT_CAPACITY = 1000;

    private long cleanupInterval = DEFAULT_CLEANUP_INTERVAL;
    private int capacity = DEFAULT_CAPACITY;
    private EvictionPolicy<K> evictionPolicy = new LRUEvictionPolicy<>();

    public InMemoryKeyValueStoreBuilder<K, V> withCleanupInterval(long millis) {
        this.cleanupInterval = millis;
        return this;
    }

    public InMemoryKeyValueStoreBuilder<K, V> withCapacity(int capacity) {
        this.capacity = capacity;
        return this;
    }

    public InMemoryKeyValueStoreBuilder<K, V> withEvictionPolicy(EvictionPolicy<K> evictionPolicy) {
        this.evictionPolicy = evictionPolicy;
        return this;
    }

    public KeyValueStore<K, V> build() {
        return new InMemoryKeyValueStore<>(capacity, cleanupInterval, evictionPolicy);
    }
}


