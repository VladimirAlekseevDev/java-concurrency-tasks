package dev.interview;

import java.time.Instant;
import java.util.UUID;

record Transfer(
        UUID id,
        String idempotencyKey,
        UUID fromAccountId,
        UUID toAccountId,
        long amountMinor,
        String currency,
        Instant createdAt
) {}
