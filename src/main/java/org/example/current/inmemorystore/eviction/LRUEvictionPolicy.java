package org.example.inmemorystore.eviction;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;

public class LRUEvictionPolicy<K> implements org.example.inmemorystore.eviction.EvictionPolicy<K> {
    private final Set<K> accessOrder = new LinkedHashSet<>();
    private final ReentrantLock lock = new ReentrantLock();

    @Override
    public void keyAccessed(K key) {
        lock.lock();
        try {
            accessOrder.remove(key);
            accessOrder.add(key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void keyAdded(K key) {
        keyAccessed(key);
    }

    @Override
    public void keyRemoved(K key) {
        lock.lock();
        try {
            accessOrder.remove(key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public K evictKey() {
        lock.lock();
        try {
            Iterator<K> it = accessOrder.iterator();
            if (it.hasNext()) {
                K evict = it.next();
                it.remove();
                return evict;
            }
            return null;
        } finally {
            lock.unlock();
        }
    }
}
