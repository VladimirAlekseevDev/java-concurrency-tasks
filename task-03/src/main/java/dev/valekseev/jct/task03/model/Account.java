package dev.valekseev.jct.task03.model;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

public class Account {

    private final UUID id;
    private final Currency currency;
    private final Lock lock = new ReentrantLock();

    private BigDecimal balance;

    public Account(UUID id, Currency currency, BigDecimal balance) {
        this.id = Objects.requireNonNull(id);
        this.currency = Objects.requireNonNull(currency);
        this.balance = Objects.requireNonNull(balance);

        if (balance.signum() < 0) {
            throw new IllegalArgumentException("Negative balance");
        }
    }

    public UUID getId() {
        return id;
    }

    public Currency getCurrency() {
        return currency;
    }

    public Lock getLock() {
        return lock;
    }

    public BigDecimal getBalance() {
        lock.lock();
        try {
            return balance;
        } finally {
            lock.unlock();
        }
    }

    public void withdraw(BigDecimal amount) {
        balance = balance.subtract(amount);
    }

    public void deposit(BigDecimal amount) {
        balance = balance.add(amount);
    }
}