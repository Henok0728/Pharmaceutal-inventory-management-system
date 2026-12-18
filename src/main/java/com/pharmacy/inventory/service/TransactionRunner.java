package com.pharmacy.inventory.service;

import java.util.function.Supplier;

@FunctionalInterface
public interface TransactionRunner {
    <T> T executeInTransaction(Supplier<T> action);
}
