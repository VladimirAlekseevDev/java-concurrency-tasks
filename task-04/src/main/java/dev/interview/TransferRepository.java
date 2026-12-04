package dev.interview;

import java.util.Optional;

interface TransferRepository {

    Optional<Transfer> getByIdempotencyKey(String idempotencyKey);

    Transfer save(Transfer transfer);
}
