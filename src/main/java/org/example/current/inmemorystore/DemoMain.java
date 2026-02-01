package org.example.current.inmemorystore;

public class DemoMain {
    public static void main(String[] args) {
        KeyValueStore<String, String> store = new InMemoryKeyValueStoreBuilder<String, String>()
            .withCleanupInterval(1000)
            .build();
    }
}
