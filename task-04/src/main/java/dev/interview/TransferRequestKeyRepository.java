package dev.interview;

interface TransferRequestKeyRepository {

    /**
     * transfer_request_key.idempotency_key is the primary key.
     * Returns true if the statement inserts and returns a row, false on conflict.
     *
     * <pre>
     * INSERT INTO transfer_request_key (idempotency_key)
     * VALUES (?)
     * ON CONFLICT (idempotency_key) DO NOTHING
     * RETURNING idempotency_key;
     * </pre>
     */
    boolean tryClaimKey(String idempotencyKey);
}
