package org.example.current.inmemorystore;

public interface KeyValueStore<K, V> {
    V get(K key);
    void put(K key, V value, long ttlInMillis);
    void delete(K key);
}
