package database;

import model.Entry;
import exceptions.DatabaseStoppedException;
import exceptions.KeyNotFoundException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

public class InMemoryDatabase<T> {
    private final Map<Integer, Entry<T>> storage;
    private volatile boolean running;
    private final AtomicBoolean cleanupRunning;
    private Thread cleanupThread;

    public InMemoryDatabase() {
        // Phase 10: Using ConcurrentHashMap for better concurrency
        this.storage = new ConcurrentHashMap<>();
        this.running = true;
        this.cleanupRunning = new AtomicBoolean(true);
        startBackgroundCleanup();
    }

    // Phase 6: Thread-safe operations using synchronized blocks
    public void put(Integer key, T value) {
        checkDatabaseState();
        synchronized (storage) {
            storage.put(key, new Entry<>(value));
        }
    }

    public void put(Integer key, T value, long ttlMillis) {
        checkDatabaseState();
        if (ttlMillis <= 0) {
            throw new IllegalArgumentException("TTL must be positive");
        }
        synchronized (storage) {
            storage.put(key, new Entry<>(value, ttlMillis));
        }
    }

    // Phase 4: Lazy expiration on GET
    public T get(Integer key) {
        if (!running) {
            // When stopped, return null instead of throwing exception for GET
            return null;
        }

        synchronized (storage) {
            Entry<T> entry = storage.get(key);
            if (entry == null) {
                throw new KeyNotFoundException("Key not found: " + key);
            }

            // Check if expired
            if (entry.isExpired()) {
                storage.remove(key);
                throw new KeyNotFoundException("Key expired: " + key);
            }

            return entry.getValue();
        }
    }

    public void delete(Integer key) {
        checkDatabaseState();
        synchronized (storage) {
            if (!storage.containsKey(key)) {
                throw new KeyNotFoundException("Key not found: " + key);
            }
            storage.remove(key);
        }
    }

    // Phase 7: Database lifecycle control
    public void stop() {
        running = false;
        cleanupRunning.set(false);
        if (cleanupThread != null) {
            cleanupThread.interrupt();
        }
    }

    public void start() {
        running = true;
        if (!cleanupThread.isAlive()) {
            startBackgroundCleanup();
        }
    }

    public boolean isRunning() {
        return running;
    }

    private void checkDatabaseState() {
        if (!running) {
            throw new DatabaseStoppedException("Database is stopped");
        }
    }

    // Phase 8: Background TTL cleanup thread
    private void startBackgroundCleanup() {
        cleanupRunning.set(true);
        cleanupThread = new Thread(() -> {
            while (cleanupRunning.get()) {
                try {
                    cleanupExpiredKeys();
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        cleanupThread.setDaemon(true);
        cleanupThread.start();
    }

    private void cleanupExpiredKeys() {
        for (Map.Entry<Integer, Entry<T>> mapEntry : storage.entrySet()) {
            if (mapEntry.getValue().isExpired()) {
                storage.remove(mapEntry.getKey());
            }
        }
    }

    public int size() {
        return storage.size();
    }

    public void clear() {
        storage.clear();
    }
}