package com.pocketgov.util;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * File lock manager that supports multi-threaded locking of the same file
 *
 * @author Zerun Li @u8014096
 */
public class FileLockManager {
    private static final ConcurrentHashMap<String, ReentrantLock> lockMap = new ConcurrentHashMap<>();

    public static void lock(UUID id) {
        lockMap.computeIfAbsent(id.toString(), k -> new ReentrantLock()).lock();
    }

    public static void unlock(UUID id) {
        ReentrantLock lock = lockMap.get(id.toString());
        if (lock != null && lock.isHeldByCurrentThread()) {
            lock.unlock();
        }
    }
}