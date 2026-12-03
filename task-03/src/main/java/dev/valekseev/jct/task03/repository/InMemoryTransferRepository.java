package dev.valekseev.jct.task03.repository;

import static dev.valekseev.jct.task03.error.TransferError.IDEMPOTENCY_CONFLICT;
import static dev.valekseev.jct.task03.error.TransferError.TRANSFER_ALREADY_EXISTS;

import dev.valekseev.jct.task03.error.TransferException;
import dev.valekseev.jct.task03.model.Transfer;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTransferRepository implements TransferRepository {

    private final Map<UUID, Transfer> transfers = new ConcurrentHashMap<>();

    @Override
    public Optional<Transfer> findByRequestId(UUID requestId) {
        return Optional.ofNullable(transfers.get(requestId));
    }

    @Override
    public void save(Transfer transfer) {
        if (transfers.putIfAbsent(transfer.requestId(), transfer) != null) {
            throw new TransferException(TRANSFER_ALREADY_EXISTS);
        }
    }
}