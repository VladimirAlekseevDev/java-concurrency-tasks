# Task 04 — Idempotent Money Transfers

- Transfer a positive amount in minor units between two distinct existing accounts. Both accounts must use the requested currency, and the sender must have sufficient funds.
- Repeating a successful request with the same idempotency key and data returns the original result without moving money again. Reusing the key with different data is rejected. Failed requests can be retried with the same key.
- Publish a `TransferCompleted` event to Kafka after a successful transfer. Return the transfer result in the same HTTP request.
- Support about 5,000 transfers per second across 20 instances sharing one PostgreSQL database, including heavily used accounts.

Repository methods, database columns, constraints, and indexes may be added.
