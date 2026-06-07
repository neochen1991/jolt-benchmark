package com.joltbenchmark.payment.service;

public record OperationResult<T>(T value, boolean created) {
}
