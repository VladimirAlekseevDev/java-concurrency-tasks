# Task 03 — Concurrent Money Transfers

- Transfer a positive amount between two distinct existing accounts in the same currency.
- Reject transfers that would overdraw the source account. Failed transfers leave both balances unchanged.
- Concurrent transfers must be atomic and deadlock-free. Transfers with no accounts in common can run in parallel.
