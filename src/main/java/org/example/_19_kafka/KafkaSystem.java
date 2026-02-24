package org.example._19_kafka;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

// The data unit
class Message {
    private final String content;
    private int offset;

    public Message(String content) { this.content = content; }
    public void setOffset(int offset) { this.offset = offset; }
    public String getContent() { return content; }
    public int getOffset() { return offset; }
}

// The unit of parallelism
class Partition {
    private final List<Message> messages = new ArrayList<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public int addMessage(Message msg) {
        lock.writeLock().lock();
        try {
            int currentOffset = messages.size();
            msg.setOffset(currentOffset);
            messages.add(msg);
            return currentOffset;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public Message getMessage(int offset) {
        lock.readLock().lock();
        try {
            if (offset >= messages.size()) return null;
            return messages.get(offset);
        } finally {
            lock.readLock().unlock();
        }
    }

    public int size() {
        lock.readLock().lock();
        try { return messages.size(); }
        finally { lock.readLock().unlock(); }
    }
}

class MessagingService {
    private final Map<String, Topic> topics = new ConcurrentHashMap<>();

    public void createTopic(String name, int partitions) {
        topics.put(name, new Topic(name, partitions));
    }

    public void publish(String topicName, String content) {
        Topic topic = topics.get(topicName);
        if (topic != null) {
            topic.publish(new Message(content));
        }
    }

    public Topic getTopic(String name) {
        return topics.get(name);
    }
}

class Topic {
    private final String name;
    private final List<Partition> partitions;
    private final AtomicInteger roundRobinCounter = new AtomicInteger(0);

    public Topic(String name, int partitionCount) {
        this.name = name;
        this.partitions = new ArrayList<>();
        for (int i = 0; i < partitionCount; i++) {
            partitions.add(new Partition());
        }
    }

    public void publish(Message msg) {
        int index = Math.abs(roundRobinCounter.getAndIncrement() % partitions.size());
        partitions.get(index).addMessage(msg);
    }

    public List<Partition> getPartitions() { return partitions; }
}

class ConsumerWorker implements Runnable {
    private final String consumerId;
    private final Partition partition;
    private int offset = 0;
    private volatile boolean running = true;

    public ConsumerWorker(String consumerId, Partition partition) {
        this.consumerId = consumerId;
        this.partition = partition;
    }

    @Override
    public void run() {
        System.out.println(consumerId + " started polling.");
        while (running) {
            Message msg = partition.getMessage(offset);
            if (msg != null) {
                System.out.println(consumerId + " consumed: " + msg.getContent() + " [Offset: " + offset + "]");
                offset++;
            } else {
                try {
                    Thread.sleep(500); // Wait for new messages
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
        }
    }

    public void stop() { this.running = false; }
}

public class KafkaSystem {
    public static void main(String[] args) throws InterruptedException {
        MessagingService broker = new MessagingService();
        String topicName = "user_onboarding";

        // 1. Setup Topic with 3 partitions
        broker.createTopic(topicName, 3);
        Topic topic = broker.getTopic(topicName);

        // 2. Start Consumers (One per partition)
        ExecutorService executor = Executors.newFixedThreadPool(3);
        List<ConsumerWorker> workers = new ArrayList<>();

        for (int i = 0; i < 3; i++) {
            ConsumerWorker worker = new ConsumerWorker("Consumer-" + i, topic.getPartitions().get(i));
            workers.add(worker);
            executor.submit(worker);
        }

        // 3. Simulate Concurrent Producers
        Thread producerThread = new Thread(() -> {
            for (int i = 1; i <= 10; i++) {
                broker.publish(topicName, "Message Payload #" + i);
                try { Thread.sleep(200); } catch (InterruptedException e) {}
            }
        });

        producerThread.start();
        producerThread.join();

        // Let consumers finish processing
        Thread.sleep(2000);
        workers.forEach(ConsumerWorker::stop);
        executor.shutdown();
    }
}
