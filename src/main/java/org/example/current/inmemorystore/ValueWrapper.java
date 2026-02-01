package org.example.current.inmemorystore;

/**
 * @param expiryTimeMillis System.currentTimeMillis() + TTL
 */
public record ValueWrapper<V>(V value, long expiryTimeMillis) {

    public boolean isExpired() {
        return expiryTimeMillis > 0 && System.currentTimeMillis() > expiryTimeMillis;
    }

    @Override
    public V value() {
        return value;
    }
}

