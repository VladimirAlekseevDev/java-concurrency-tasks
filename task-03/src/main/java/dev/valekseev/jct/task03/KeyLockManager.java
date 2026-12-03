package dev.valekseev.jct.task03;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

public class KeyLockManager<K extends Comparable<? super K>> {

    private final Map<K, Lock> locks =
            new ConcurrentHashMap<>();

    public Lock getLock(K accountId) {
        return locks.computeIfAbsent(
                accountId,
                id -> new ReentrantLock()
        );
    }

    public <T> T withLock(K key, Supplier<T> action) {
        Lock lock = getLock(key);

        lock.lock();
        try {
            return action.get();
        } finally {
            lock.unlock();
        }
    }

    public <T> T withLocks(K firstKey, K secondKey, Supplier<T> action) {
        if (firstKey.equals(secondKey)) {
            return withLock(firstKey, action);
        }

        boolean ordered = firstKey.compareTo(secondKey) < 0;

        K first = ordered ? firstKey : secondKey;
        K second = ordered ? secondKey : firstKey;

        return withLock(first, () -> withLock(second, action));
    }

}
