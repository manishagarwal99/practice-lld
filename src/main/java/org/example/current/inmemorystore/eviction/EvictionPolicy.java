package org.example.current.inmemorystore.eviction;

public interface EvictionPolicy<K> {
    void keyAccessed(K key);        // Called on get/put
    void keyAdded(K key);           // Called on put
    void keyRemoved(K key);         // Called on delete/evict
    K evictKey();                   // Returns the key to evict (on capacity breach)
}

