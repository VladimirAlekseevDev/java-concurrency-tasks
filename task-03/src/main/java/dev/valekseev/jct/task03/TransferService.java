package dev.valekseev.jct.task03;

import static dev.valekseev.jct.task03.error.TransferError.ACCOUNT_NOT_FOUND;
import static dev.valekseev.jct.task03.error.TransferError.CURRENCY_MISMATCH;
import static dev.valekseev.jct.task03.error.TransferError.INSUFFICIENT_FUNDS;
import static dev.valekseev.jct.task03.error.TransferError.INVALID_AMOUNT;
import static dev.valekseev.jct.task03.error.TransferError.MISSING_REQIRED_FIELDS;
import static dev.valekseev.jct.task03.error.TransferError.SAME_ACCOUNT;

import dev.valekseev.jct.task03.error.TransferException;
import dev.valekseev.jct.task03.model.Account;
import dev.valekseev.jct.task03.dto.TransferRequest;
import dev.valekseev.jct.task03.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.UUID;
import java.util.concurrent.locks.Lock;

public class TransferService {

    private final AccountLockManager accountLockManager;
    private final AccountRepository accountRepository;

    public TransferService(AccountLockManager accountLockManager,
                           AccountRepository accountRepository) {
        this.accountLockManager = accountLockManager;
        this.accountRepository = accountRepository;
    }

    public void transfer(TransferRequest request) {
        validate(request);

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
                executeTransfer(source, target, request.amount());
            } finally {
                secondLock.unlock();
            }
        } finally {
            firstLock.unlock();
        }
    }

    private void executeTransfer(Account source, Account target, BigDecimal amount) {
        if (source.getBalance().compareTo(amount) < 0) {
            throw new TransferException(INSUFFICIENT_FUNDS);
        }

        source.withdraw(amount);
        target.deposit(amount);
    }

    private Account findAccountByIdOrThrow(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new TransferException(ACCOUNT_NOT_FOUND));
    }

    private void validate(TransferRequest request) {
        if (request == null
            || request.sourceAccountId() == null
            || request.targetAccountId() == null
            || request.amount() == null) {
            throw new TransferException(MISSING_REQIRED_FIELDS);
        }

        if (request.amount().signum() <= 0) {
            throw new TransferException(INVALID_AMOUNT);
        }

        if (request.sourceAccountId().equals(request.targetAccountId())) {
            throw new TransferException(SAME_ACCOUNT);
        }
    }
}