package dev.interview;

import java.time.Clock;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

class TransferServiceImpl implements TransferService {

    private final AccountRepository accountRepository;
    private final TransferRepository transferRepository;
    private final TransferRequestKeyRepository transferRequestKeyRepository;
    private final TransactionRunner transactionRunner;
    private final Clock clock;

    public TransferServiceImpl(AccountRepository accountRepository,
                               TransferRepository transferRepository,
                               TransferRequestKeyRepository transferRequestKeyRepository,
                               TransactionRunner transactionRunner,
                               Clock clock) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
        this.transferRequestKeyRepository = transferRequestKeyRepository;
        this.transactionRunner = transactionRunner;
        this.clock = clock;
    }

    @Override
    public Transfer transfer(TransferRequest request) {
        validateRequest(request);
        return transactionRunner.inTransaction(() -> {
            Optional<Transfer> existingTransfer = checkIfExecutedTransferExists(request);
            if (existingTransfer.isPresent()) {
                return existingTransfer.get();
            }

            if (transferRequestKeyRepository.tryClaimKey(request.idempotencyKey())) {
                return executeTransfer(request);
            }

            return checkIfExecutedTransferExists(request)
                    .orElseThrow(() -> new IllegalStateException("Claimed key has no completed transfer"));
        });
    }

    private Optional<Transfer> checkIfExecutedTransferExists(TransferRequest request) {
        Optional<Transfer> executedTransferOptional =
                transferRepository.getByIdempotencyKey(request.idempotencyKey());

        executedTransferOptional.ifPresent(t -> {
            if (!request.fromAccountId().equals(t.fromAccountId())
                    || !request.toAccountId().equals(t.toAccountId())
                    || request.amountMinor() != t.amountMinor()
                    || !request.currency().equals(t.currency())) {
                throw new TransferException(ErrorCode.IDEMPOTENCY_CONFLICT);
            }
        });

        return executedTransferOptional;
    }

    private Transfer executeTransfer(TransferRequest request) {
        boolean ordered = request.fromAccountId().compareTo(request.toAccountId()) < 0;

        Account firstAccount = ordered ? getAccountByIdOrThrow(request.fromAccountId())
                : getAccountByIdOrThrow(request.toAccountId());
        Account secondAccount = ordered ? getAccountByIdOrThrow(request.toAccountId())
                : getAccountByIdOrThrow(request.fromAccountId());

        Account fromAccount = ordered ? firstAccount : secondAccount;
        Account toAccount = ordered ? secondAccount : firstAccount;

        if (!request.currency().equals(fromAccount.currency())
                || !request.currency().equals(toAccount.currency())) {
            throw new TransferException(ErrorCode.CURRENCY_MISMATCH);
        }
        if (fromAccount.balanceMinor() < request.amountMinor()) {
            throw new TransferException(ErrorCode.NOT_ENOUGH_FUNDS);
        }

        long updatedFromBalance = fromAccount.balanceMinor() - request.amountMinor();
        long updatedToBalance = Math.addExact(toAccount.balanceMinor(), request.amountMinor());
        accountRepository.updateBalance(fromAccount.id(), updatedFromBalance);
        accountRepository.updateBalance(toAccount.id(), updatedToBalance);

        Transfer executedTransfer = new Transfer(
                null,
                request.idempotencyKey(),
                request.fromAccountId(),
                request.toAccountId(),
                request.amountMinor(),
                request.currency(),
                Instant.now(clock)
        );
        return transferRepository.save(executedTransfer);
    }

    private Account getAccountByIdOrThrow(UUID accountId) {
        return accountRepository.getForUpdateById(accountId)
                .orElseThrow(() -> new TransferException(ErrorCode.ACCOUNT_NOT_FOUND));
    }

    private void validateRequest(TransferRequest request) {
        if (request == null
            || request.idempotencyKey() == null
            || request.fromAccountId() == null
            || request.toAccountId() == null
            || request.currency() == null) {
            throw new TransferException(ErrorCode.MISSING_REQUIRED_FIELDS);
        }

        if (request.fromAccountId().equals(request.toAccountId())) {
            throw new TransferException(ErrorCode.SAME_ACCOUNT);
        }
        if (request.amountMinor() <= 0) {
            throw new TransferException(ErrorCode.NOT_POSITIVE_AMOUNT);
        }
    }
}
