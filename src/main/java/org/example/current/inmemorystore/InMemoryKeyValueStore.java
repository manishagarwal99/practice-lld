package org.example.current.inmemorystore;


import org.example.current.inmemorystore.cleaners.DefaultExpiredEntryCleaner;
import org.example.current.inmemorystore.cleaners.ExpiredEntryCleaner;
import org.example.inmemorystore.eviction.EvictionPolicy;

import java.util.concurrent.ConcurrentHashMap;

public class InMemoryKeyValueStore<K, V> implements KeyValueStore<K, V> {
    private final ConcurrentHashMap<K, ValueWrapper<V>> store = new ConcurrentHashMap<>();

    private final EvictionPolicy<K> evictionPolicy;
    private final int capacity;

    public InMemoryKeyValueStore(int capacity, long cleanupIntervalMs, EvictionPolicy<K> evictionPolicy) {
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
        ExpiredEntryCleaner cleaner = new DefaultExpiredEntryCleaner<>(store, cleanupIntervalMs);
        cleaner.start();
    }

    @Override
    public V get(K key) {
        ValueWrapper<V> wrapper = store.get(key);
        if (wrapper == null || wrapper.isExpired()) {
            store.remove(key);
            evictionPolicy.keyRemoved(key);
            return null;
        }
        evictionPolicy.keyAccessed(key);
        return wrapper.value();
    }

    @Override
    public void put(K key, V value, long ttlInMillis) {
        if (store.size() >= capacity && !store.containsKey(key)) {
            K evictKey = evictionPolicy.evictKey();
            if (evictKey != null) {
                store.remove(evictKey);
            }
        }
        long expiry = ttlInMillis > 0 ? System.currentTimeMillis() + ttlInMillis : -1;
        store.put(key, new ValueWrapper<>(value, expiry));
        evictionPolicy.keyAdded(key);
    }

    @Override
    public void delete(K key) {
        store.remove(key);
        evictionPolicy.keyRemoved(key);
    }
}
