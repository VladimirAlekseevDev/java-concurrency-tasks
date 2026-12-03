package dev.valekseev.jct.task03;

import dev.valekseev.jct.task03.errors.AccountNotFoundException;
import dev.valekseev.jct.task03.errors.InsufficientFundsException;
import dev.valekseev.jct.task03.model.Account;
import dev.valekseev.jct.task03.model.TransferRequest;
import dev.valekseev.jct.task03.repository.AccountRepository;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.UUID;

public class TransferService {

    private final AccountRepository accountRepository;

    public TransferService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public void transfer(TransferRequest request) {
        validate(request);

        Account source = findAccount(request.sourceAccountId());
        Account target = findAccount(request.targetAccountId());

        if (!source.getCurrency().equals(target.getCurrency())) {
            throw new IllegalArgumentException("Currency mismatch");
        }

        boolean sourceFirst =
                source.getId().compareTo(target.getId()) < 0;

        Account first = sourceFirst ? source : target;
        Account second = sourceFirst ? target : source;

        first.getLock().lock();
        try {
            second.getLock().lock();
            try {
                executeTransfer(source, target, request.amount());
            } finally {
                second.getLock().unlock();
            }
        } finally {
            first.getLock().unlock();
        }
    }

    private void executeTransfer(
            Account source,
            Account target,
            BigDecimal amount
    ) {
        if (source.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException();
        }

        source.withdraw(amount);
        target.deposit(amount);
    }

    private Account findAccount(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    private void validate(TransferRequest request) {
        Objects.requireNonNull(request);
        Objects.requireNonNull(request.sourceAccountId());
        Objects.requireNonNull(request.targetAccountId());
        Objects.requireNonNull(request.amount());

        if (request.amount().signum() <= 0) {
            throw new IllegalArgumentException("Invalid amount");
        }

        if (request.sourceAccountId().equals(request.targetAccountId())) {
            throw new IllegalArgumentException("Same account");
        }
    }
}