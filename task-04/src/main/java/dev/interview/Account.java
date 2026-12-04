package dev.interview;

import java.util.UUID;

record Account(UUID id, String currency, long balanceMinor) {}
