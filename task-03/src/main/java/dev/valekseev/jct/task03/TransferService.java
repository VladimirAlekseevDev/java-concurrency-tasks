package dev.valekseev.jct.task03;

import static dev.valekseev.jct.task03.error.TransferError.ACCOUNT_NOT_FOUND;
import static dev.valekseev.jct.task03.error.TransferError.CURRENCY_MISMATCH;
import static dev.valekseev.jct.task03.error.TransferError.IDEMPOTENCY_CONFLICT;
import static dev.valekseev.jct.task03.error.TransferError.INSUFFICIENT_FUNDS;
import static dev.valekseev.jct.task03.error.TransferError.INVALID_AMOUNT;
import static dev.valekseev.jct.task03.error.TransferError.MISSING_REQUIRED_FIELDS;
import static dev.valekseev.jct.task03.error.TransferError.SAME_ACCOUNT;

import dev.valekseev.jct.task03.error.TransferException;
import dev.valekseev.jct.task03.model.Account;
import dev.valekseev.jct.task03.dto.TransferRequest;
import dev.valekseev.jct.task03.model.Transfer;
import dev.valekseev.jct.task03.repository.AccountRepository;
import dev.valekseev.jct.task03.repository.TransferRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.locks.Lock;

public class TransferService {

    private final KeyLockManager accountLockManager;
    private final KeyLockManager requestLockManager;

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;

    public TransferService(KeyLockManager accountLockManager,
                           KeyLockManager requestLockManager,
                           AccountRepository accountRepository,
                           TransferRepository transferRepository) {
        this.accountLockManager = accountLockManager;
        this.requestLockManager = requestLockManager;
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    public Transfer transfer(TransferRequest request) {
        validateTransferRequest(request);

        Lock requestLock =
                requestLockManager.getLock(request.requestId());

        requestLock.lock();
        try {
            Optional<Transfer> existing = transferRepository.findByRequestId(request.requestId());

            if (existing.isPresent()) {
                validateSameTransfer(existing.get(), request);
                return existing.get();
            }

            Transfer transfer = performTransfer(request);

            return transfer;
        } finally {
            requestLock.unlock();
        }
    }

    private Transfer performTransfer(TransferRequest request) {
        Account source = findAccountByIdOrThrow(request.sourceAccountId());
        Account target = findAccountByIdOrThrow(request.targetAccountId());

        if (!source.getCurrency().equals(target.getCurrency())) {
            throw new TransferException(CURRENCY_MISMATCH);
        }

        boolean sourceFirst = source.getId().compareTo(target.getId()) < 0;
        UUID firstId = sourceFirst ? source.getId() : target.getId();
        UUID secondId = sourceFirst ? target.getId() : source.getId();

        Lock firstLock = accountLockManager.getLock(firstId);
        Lock secondLock = accountLockManager.getLock(secondId);

        firstLock.lock();
        try {
            secondLock.lock();
            try {
                if (source.getBalance().compareTo(request.amount()) < 0) {
                    throw new TransferException(INSUFFICIENT_FUNDS);
                }

                source.withdraw(request.amount());
                target.deposit(request.amount());

                Transfer transfer = new Transfer(
                        request.requestId(),
                        source.getId(),
                        target.getId(),
                        request.amount(),
                        Instant.now()
                );
                transferRepository.save(transfer);

                return transfer;
            } finally {
                secondLock.unlock();
            }
        } finally {
            firstLock.unlock();
        }
    }

    private Account findAccountByIdOrThrow(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new TransferException(ACCOUNT_NOT_FOUND));
    }

    private void validateTransferRequest(TransferRequest request) {
        if (request == null
            || request.requestId() == null
            || request.sourceAccountId() == null
            || request.targetAccountId() == null
            || request.amount() == null) {
            throw new TransferException(MISSING_REQUIRED_FIELDS);
        }

        if (request.amount().signum() <= 0) {
            throw new TransferException(INVALID_AMOUNT);
        }

        if (request.sourceAccountId().equals(request.targetAccountId())) {
            throw new TransferException(SAME_ACCOUNT);
        }
    }

    private void validateSameTransfer(Transfer first, TransferRequest second) {
        boolean isSameTransfer = first.sourceAccountId().equals(second.sourceAccountId())
                && first.targetAccountId().equals(second.targetAccountId())
                && first.amount().compareTo(second.amount()) == 0;

        if (!isSameTransfer) {
            throw new TransferException(IDEMPOTENCY_CONFLICT);
        }
    }
}