package dev.valekseev.jct.task03.repository;

import dev.valekseev.jct.task03.model.Account;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAccountRepository implements AccountRepository {

    private final Map<UUID, Account> accounts =
            new ConcurrentHashMap<>();

    @Override
    public void add(Account account) {
        if (accounts.putIfAbsent(account.getId(), account) != null) {
            throw new IllegalArgumentException("Account already exists");
        }
    }

    @Override
    public Optional<Account> findById(UUID id) {
        return Optional.ofNullable(accounts.get(id));
    }

}
