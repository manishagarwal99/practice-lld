package org.example._7_tuflogger.logger_with_storage;


import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.Deque;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

/**
 * This is a demonstration of logger with storage and singleton manager
 */
public class Demo {

    public static void main(String[] args) {
        LogManager manager = LogManager.getInstance();

        // Get loggers for different components
        Logger paymentLogger = manager.getLogger("Payment");
        Logger userLogger = manager.getLogger("User");

        // Set log levels
        paymentLogger.setLevel(LogLevel.DEBUG);
        userLogger.setLevel(LogLevel.WARN);

        // Log messages
        paymentLogger.debug("Processing payment");
        paymentLogger.info("Payment successful");
        userLogger.info("User login"); // Won't be logged (below WARN)
        userLogger.error("User authentication failed");

        // Get logs
        List<LogEntry> paymentLogs = paymentLogger.getLogs();
        List<LogEntry> errorLogs = userLogger.getLogs(LogLevel.ERROR);

        System.out.println("\nPayment Logs:");
        paymentLogs.forEach(System.out::println);

        System.out.println("\nUser Error Logs:");
        errorLogs.forEach(System.out::println);
    }
}

class LogManager {
    private static LogManager instance;
    private final Map<String, Logger> loggers;
    private final LogStorage storage;

    private LogManager() {
        this.loggers = new ConcurrentHashMap<>();
        this.storage = new LogStorage(10000); // Max 10k logs
    }

    public static synchronized LogManager getInstance() {
        if (instance == null) {
            instance = new LogManager();
        }
        return instance;
    }

    public Logger getLogger(String namespace) {
        return loggers.computeIfAbsent(namespace,
            ns -> new LoggerImpl(ns, storage));
    }

    public void setGlobalLevel(LogLevel level) {
        loggers.values().forEach(logger -> logger.setLevel(level));
    }

    public List<LogEntry> getAllLogs() {
        return storage.getAllLogs();
    }

    public void clearAllLogs() {
        storage.clearLogs();
    }
}

class LogStorage {
    private final List<LogEntry> logs;
    private final int maxSize;

    /**
     * Your LogStorage uses synchronized on every method (addLog, getLogs, etc.).
     * In a system with thousands of threads logging simultaneously, this creates a massive bottleneck.
     * Every thread will be blocked waiting for the monitor lock of the logs list.
     * <p>
     * Removing from the head of an ArrayList requires shifting every other element.
     * If maxSize is 10,000, every new log after the limit is reached will trigger 9,999 shifts.
     * This is very expensive.
     * <p>
     * Read vs. Write Contention: While a thread is reading logs (which involves a stream().filter()—a relatively slow operation),
     * all other threads trying to write logs are completely blocked.
     */
    public LogStorage(int maxSize) {
        this.logs = new ArrayList<>();
        this.maxSize = maxSize;
    }

    public synchronized void addLog(LogEntry entry) {
        if (logs.size() >= maxSize) {
            logs.remove(0); // Remove oldest
        }
        logs.add(entry);
    }

    public synchronized List<LogEntry> getLogs(String namespace) {
        return logs.stream()
            .filter(log -> log.getNamespace().equals(namespace))
            .collect(Collectors.toList());
    }

    public synchronized List<LogEntry> getLogs(String namespace, LogLevel level) {
        return logs.stream()
            .filter(log -> log.getNamespace().equals(namespace))
            .filter(log -> log.getLevel() == level)
            .collect(Collectors.toList());
    }

    public synchronized List<LogEntry> getLogs(String namespace, long startTime, long endTime) {
        return logs.stream()
            .filter(log -> log.getNamespace().equals(namespace))
            .filter(log -> log.getTimestamp() >= startTime && log.getTimestamp() <= endTime)
            .collect(Collectors.toList());
    }

    public synchronized List<LogEntry> getAllLogs() {
        return new ArrayList<>(logs);
    }

    public synchronized void clearLogs() {
        logs.clear();
    }
}

class LogStorageV2WithDeque {

    /**
     * The O(N) Eviction: When you remove the oldest log from the levelIndex (an ArrayList),
     * you have to search for that object and shift elements.
     * As the buffer fills up, this becomes a major bottleneck.
     * <p>
     * Lock Contention: While ReadWriteLock is better than synchronized, the writeLock still blocks all readers.
     * If one thread is slow at adding a log (perhaps due to that O(N) removal), no one can read.
     * <p>
     * The Index Structure: Your levelIndex maps to a List.
     * If I want to find logs for a specific namespace and level, I'm still doing a linear scan through that list.
     */
    // Circular buffer using ArrayDeque - O(1) add and remove
    private final Deque<LogEntry> logs;
    private final int maxSize;

    // Index by log level for fast filtering
    private final Map<LogLevel, List<LogEntry>> levelIndex;

    // ReadWriteLock: multiple readers, single writer
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public LogStorageV2WithDeque(int maxSize) {
        this.maxSize = maxSize;
        this.logs = new ArrayDeque<>(maxSize);
        this.levelIndex = new EnumMap<>(LogLevel.class);

        // Initialize level index
        for (LogLevel level : LogLevel.values()) {
            levelIndex.put(level, new ArrayList<>());
        }
    }

    /**
     * O(1) add with O(1) eviction
     * Write lock - only one writer at a time
     */
    public void addLog(LogEntry entry) {
        lock.writeLock().lock();
        try {
            // Remove oldest if at capacity - O(1) with Deque
            if (logs.size() >= maxSize) {
                LogEntry removed = logs.removeFirst(); // O(1)
                levelIndex.get(removed.getLevel()).remove(removed); // O(N) but unavoidable
            }

            // Add new log - O(1)
            logs.addLast(entry);
            levelIndex.get(entry.getLevel()).add(entry);

        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Get logs by namespace and level - uses index for optimization
     */
    public List<LogEntry> getLogs(LogLevel level) {
        lock.readLock().lock();
        try {
            List<LogEntry> result = new ArrayList<>();
            // Use level index to reduce search space
            for (LogEntry log : levelIndex.get(level)) {
                result.add(log);
            }
            return result;
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Get logs by time range
     */
    public List<LogEntry> getLogs(long startTime, long endTime) {
        lock.readLock().lock();
        try {
            List<LogEntry> result = new ArrayList<>();
            for (LogEntry log : logs) {
                if (log.getTimestamp() >= startTime &&
                    log.getTimestamp() <= endTime) {
                    result.add(log);
                }
            }
            return result;
        } finally {
            lock.readLock().unlock();
        }
    }

    public void clearLogs() {
        lock.writeLock().lock();
        try {
            logs.clear();
            levelIndex.values().forEach(List::clear);
        } finally {
            lock.writeLock().unlock();
        }
    }
}

class LogStorageV3WithConcurrentQueueAndTimeBasedIndex {

    /**
     * Here we use lock free data structures
     */
    private final int maxSize;
    private final AtomicInteger currentSize = new AtomicInteger(0);

    // Primary Storage for Eviction (O(1))
    private final ConcurrentLinkedQueue<LogEntry> mainStorage = new ConcurrentLinkedQueue<>();

    // Index for Time-based range searches (O(log N))
    private final ConcurrentSkipListMap<Long, LogEntry> timeIndex = new ConcurrentSkipListMap<>();

    // Indices for Category-based searches (O(1) access to the queue)
    private final ConcurrentHashMap<LogLevel, ConcurrentLinkedQueue<LogEntry>> levelIndex = new ConcurrentHashMap<>();

    public LogStorageV3WithConcurrentQueueAndTimeBasedIndex(int maxSize) {
        this.maxSize = maxSize;
        for (LogLevel level : LogLevel.values()) {
            levelIndex.put(level, new ConcurrentLinkedQueue<>());
        }
    }

    public void addLog(LogEntry entry) {
        // 1. Add to main and category index
        mainStorage.add(entry);
        levelIndex.get(entry.getLevel()).add(entry);

        // 2. Add to time index (using timestamp as key)
        // Note: For production, we'd handle duplicate timestamps with a sequence ID
        timeIndex.put(entry.getTimestamp(), entry);

        // 3. Simple O(1) Eviction
        if (currentSize.incrementAndGet() > maxSize) {
            LogEntry oldest = mainStorage.poll();
            if (oldest != null) {
                // Remove from timeIndex to prevent memory leak.
                //If two logs have the exact same millisecond, we might
                // accidentally remove the wrong one or leave a stale entry behind.
                timeIndex.remove(oldest.getTimestamp());
                currentSize.decrementAndGet();
            }
        }
    }

    // O(log N) to find the range, then O(K) to collect
    public List<LogEntry> getLogsByTime(long start, long end) {
        return new ArrayList<>(timeIndex.subMap(start, end).values());
    }
}

class LogKey implements Comparable<LogKey> {
    final long timestamp;
    final long serialId;

    LogKey(long timestamp, long serialId) {
        this.timestamp = timestamp;
        this.serialId = serialId;
    }

    @Override
    public int compareTo(LogKey other) {
        // Sort primarily by timestamp for subMap range queries
        if (this.timestamp != other.timestamp) {
            return Long.compare(this.timestamp, other.timestamp);
        }
        // If timestamps match, sort by serialId to ensure uniqueness
        return Long.compare(this.serialId, other.serialId);
    }
}

class LogStorageV4WithUniqueLogKey {
    private final int maxSize;
    private final AtomicLong serialIdGenerator = new AtomicLong(0);

    // Main storage for FIFO eviction order
    private final ConcurrentLinkedQueue<LogEntry> mainStorage = new ConcurrentLinkedQueue<>();

    // Sorted index for time-range queries and unique removal
    private final ConcurrentSkipListMap<LogKey, LogEntry> timeIndex = new ConcurrentSkipListMap<>();

    public LogStorageV4WithUniqueLogKey(int maxSize) {
        this.maxSize = maxSize;
    }

    public void addLog(LogEntry entry) {
        // Create the unique composite key
        LogKey key = new LogKey(entry.getTimestamp(), serialIdGenerator.getAndIncrement());
        entry.setInternalKey(key);

        // 1. O(1) Write to main queue
        mainStorage.add(entry);

        // 2. O(log N) Write to sorted index
        timeIndex.put(key, entry);

        // 3. O(log N) Targeted Eviction
        if (timeIndex.size() > maxSize) {
            LogEntry oldest = mainStorage.poll();
            if (oldest != null) {
                // Guaranteed to remove exactly the right entry via unique key
                timeIndex.remove(oldest.getInternalKey());
            }
        }
    }

    /**
     * O(log N + K) Range Retrieval
     * Now truly optimized for Time searches!
     */
    public List<LogEntry> getLogsByTime(long start, long end) {
        // Create search boundaries (serialId 0 to MAX to cover all logs in that ms)
        LogKey startKey = new LogKey(start, 0);
        LogKey endKey = new LogKey(end, Long.MAX_VALUE);

        // subMap is O(log N), then we just collect the values
        return new ArrayList<>(timeIndex.subMap(startKey, true, endKey, true).values());
    }
}

class LoggerImpl implements Logger {
    private final String namespace;
    private LogLevel currentLevel;
    private final LogStorage storage;

    public LoggerImpl(String namespace, LogStorage storage) {
        this.namespace = namespace;
        this.currentLevel = LogLevel.INFO; // default
        this.storage = storage;
    }

    @Override
    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }

    @Override
    public void info(String message) {
        log(LogLevel.INFO, message);
    }

    @Override
    public void warn(String message) {
        log(LogLevel.WARN, message);
    }

    @Override
    public void error(String message) {
        log(LogLevel.ERROR, message);
    }

    @Override
    public void fatal(String message) {
        log(LogLevel.FATAL, message);
    }

    private void log(LogLevel level, String message) {
        if (level.getPriority() >= currentLevel.getPriority()) {
            LogEntry entry = new LogEntry(namespace, level, message);
            storage.addLog(entry);
            System.out.println(entry); // Console output
        }
    }

    @Override
    public void setLevel(LogLevel level) {
        this.currentLevel = level;
    }

    @Override
    public LogLevel getLevel() {
        return currentLevel;
    }

    @Override
    public List<LogEntry> getLogs() {
        return storage.getLogs(namespace);
    }

    @Override
    public List<LogEntry> getLogs(LogLevel level) {
        return storage.getLogs(namespace, level);
    }

    @Override
    public List<LogEntry> getLogs(long startTime, long endTime) {
        return storage.getLogs(namespace, startTime, endTime);
    }
}

interface Logger {
    void debug(String message);

    void info(String message);

    void warn(String message);

    void error(String message);

    void fatal(String message);

    void setLevel(LogLevel level);

    LogLevel getLevel();

    List<LogEntry> getLogs();

    List<LogEntry> getLogs(LogLevel level);

    List<LogEntry> getLogs(long startTime, long endTime);
}

class LogEntry {
    private final String namespace;
    private final LogLevel level;
    private final String message;
    private final long timestamp;
    private LogKey logKey;

    public LogEntry(String namespace, LogLevel level, String message) {
        this.namespace = namespace;
        this.level = level;
        this.message = message;
        this.timestamp = System.currentTimeMillis();
    }

    // Getters
    public String getNamespace() {
        return namespace;
    }

    public LogLevel getLevel() {
        return level;
    }

    public String getMessage() {
        return message;
    }

    public long getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - %s: %s",
            new Date(timestamp), namespace, level, message);
    }

    public void setInternalKey(LogKey key) {
        this.logKey = key;
    }

    public LogKey getInternalKey() {
        return this.logKey;
    }
}

enum LogLevel {
    DEBUG(1),
    INFO(2),
    WARN(3),
    ERROR(4),
    FATAL(5);

    private final int priority;

    LogLevel(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }
}