# Task 03 — Concurrent Money Transfers

Implement an in-memory `TransferService` with a fixed set of accounts keyed by ID. Each account has a currency and a non-negative `long` balance in minor units. Use only the JDK for the implementation.

- `transfer(from, to, amount)` moves a positive amount between two distinct existing accounts in the same currency. Reject invalid arguments or mismatched currencies with `IllegalArgumentException` and unknown accounts with `NoSuchElementException`.
- Reject insufficient funds with `IllegalStateException` and balance overflow with `ArithmeticException`. A transfer is atomic and a failed transfer leaves both balances unchanged.
- `getBalance(accountId)` returns the current balance safely during concurrent transfers and throws `NoSuchElementException` for an unknown account.
- Concurrent transfers must avoid deadlock, including opposite-direction transfers. Transfers that share no account must be able to run in parallel.
