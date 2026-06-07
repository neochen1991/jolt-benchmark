package com.joltbenchmark.payment.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import org.springframework.stereotype.Service;

@Service
public class PaymentAuditService {
    private static final Path AUDIT_FILE = Path.of("/tmp/payment-service-audit.log");

    public void write(String line) {
        try {
            Files.writeString(
                    AUDIT_FILE,
                    line + System.lineSeparator(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}
