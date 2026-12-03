package dev.valekseev.jct.task03;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class AccountLockManager {

    private final Map<UUID, Lock> locks =
            new ConcurrentHashMap<>();

    public Lock getLock(UUID accountId) {
        return locks.computeIfAbsent(
                accountId,
                id -> new ReentrantLock()
        );
    }

}
