package dev.valekseev.jct.task03.repository;

import dev.valekseev.jct.task03.model.Transfer;
import java.util.Optional;
import java.util.UUID;

public interface TransferRepository {

    Optional<Transfer> findByRequestId(UUID requestId);

    void save(Transfer transfer);

}
