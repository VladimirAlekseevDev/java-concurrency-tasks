package dev.valekseev.jct.task03.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferRequest(
        UUID requestId,
        UUID sourceAccountId,
        UUID targetAccountId,
        BigDecimal amount) {
}
