package org.example.current.inmemorystore.cleaners;

import org.example.current.inmemorystore.ValueWrapper;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DefaultExpiredEntryCleaner<K, V> implements ExpiredEntryCleaner {
    private final ConcurrentHashMap<K, ValueWrapper<V>> store;
    private final long interval;
    private final ScheduledExecutorService executor;

    public DefaultExpiredEntryCleaner(ConcurrentHashMap<K, ValueWrapper<V>> store, long interval) {
        this.store = store;
        this.interval = interval;
        this.executor = Executors.newSingleThreadScheduledExecutor();
    }

    @Override
    public void start() {
        executor.scheduleAtFixedRate(() -> {
            for (Map.Entry<K, ValueWrapper<V>> entry : store.entrySet()) {
                if (entry.getValue().isExpired()) {
                    store.remove(entry.getKey(), entry.getValue());
                }
            }
        }, interval, interval, TimeUnit.MILLISECONDS);
    }

    @Override
    public void stop() {
        executor.shutdownNow();
    }
}

