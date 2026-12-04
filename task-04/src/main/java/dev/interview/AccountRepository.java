package dev.interview;

import java.util.Optional;
import java.util.UUID;

interface AccountRepository {

    /**
     * SELECT * FROM account WHERE idempotency_key=:id FOR NO KEY UPDATE;
     */
    Optional<Account> getForUpdateById(UUID id);

    void updateBalance(UUID id, long updatedBalance);
}
