package dev.valekseev.jct.task03.model;

import java.math.BigDecimal;
import java.util.UUID;

public record TransferRequest(
        UUID sourceAccountId,
        UUID targetAccountId,
        BigDecimal amount) {
}
