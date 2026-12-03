package dev.valekseev.jct.task03.repository;

import dev.valekseev.jct.task03.model.Account;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    void add(Account account);

    Optional<Account> findById(UUID id);

}
