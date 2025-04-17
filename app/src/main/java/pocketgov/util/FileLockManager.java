package pocketgov.util;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * File lock manager that supports multi-threaded locking of the same file
 *
 * @author Zerun Li
 */
public class FileLockManager {
    private static final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    public static void lock(String key) {
        lockMap.computeIfAbsent(key, k -> new ReentrantLock()).lock();
    }

    public static void unlock(String key) {
        ReentrantLock lock = lockMap.get(key);
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}