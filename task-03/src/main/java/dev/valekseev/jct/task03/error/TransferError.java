package dev.valekseev.jct.task03.error;

public enum TransferError {

    ACCOUNT_NOT_FOUND,
    INSUFFICIENT_FUNDS,
    MISSING_REQUIRED_FIELDS,
    INVALID_AMOUNT,
    SAME_ACCOUNT,
    CURRENCY_MISMATCH,
    IDEMPOTENCY_CONFLICT;

}
