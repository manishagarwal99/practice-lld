package org.example.current.inmemorystore.eviction;

import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;

public class LFUEvictionPolicy<K> implements EvictionPolicy<K> {
    private final Map<K, Integer> frequencyMap = new HashMap<>();
    private final TreeMap<Integer, LinkedHashSet<K>> frequencyKeys = new TreeMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    @Override
    public void keyAccessed(K key) {
        lock.lock();
        try {
            if (!frequencyMap.containsKey(key)) return;

            int freq = frequencyMap.get(key);
            frequencyMap.put(key, freq + 1);

            frequencyKeys.get(freq).remove(key);
            if (frequencyKeys.get(freq).isEmpty()) {
                frequencyKeys.remove(freq);
            }

            frequencyKeys.computeIfAbsent(freq + 1, f -> new LinkedHashSet<>()).add(key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void keyAdded(K key) {
        lock.lock();
        try {
            frequencyMap.put(key, 1);
            frequencyKeys.computeIfAbsent(1, f -> new LinkedHashSet<>()).add(key);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void keyRemoved(K key) {
        lock.lock();
        try {
            Integer freq = frequencyMap.remove(key);
            if (freq != null) {
                LinkedHashSet<K> keys = frequencyKeys.get(freq);
                if (keys != null) {
                    keys.remove(key);
                    if (keys.isEmpty()) {
                        frequencyKeys.remove(freq);
                    }
                }
            }
        } finally {
            lock.unlock();
        }
    }

    @Override
    public K evictKey() {
        lock.lock();
        try {
            if (frequencyKeys.isEmpty()) return null;

            Map.Entry<Integer, LinkedHashSet<K>> entry = frequencyKeys.firstEntry();
            Iterator<K> it = entry.getValue().iterator();
            if (!it.hasNext()) return null;

            K key = it.next();
            it.remove();
            if (entry.getValue().isEmpty()) {
                frequencyKeys.remove(entry.getKey());
            }
            frequencyMap.remove(key);
            return key;
        } finally {
            lock.unlock();
        }
    }
}

