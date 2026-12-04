package dev.interview;

import java.util.function.Supplier;

interface TransactionRunner {

    /**
     * Runs the callback and its repository calls in one READ COMMITTED transaction.
     * Commits before returning the result and rolls back if the callback throws.
     */
    <T> T inTransaction(Supplier<T> work);
}
