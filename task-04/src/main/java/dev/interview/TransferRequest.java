package dev.interview;

import java.util.UUID;

record TransferRequest(
        String idempotencyKey,
        UUID fromAccountId,
        UUID toAccountId,
        long amountMinor,
        String currency
) {}
