package dev.valekseev.jct.task03.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record Transfer(
        UUID requestId,
        UUID sourceAccountId,
        UUID targetAccountId,
        BigDecimal amount,
        Instant completedAt
) {}
