package com.joltbenchmark.payment.service;

import com.joltbenchmark.payment.domain.PaymentOrder;
import com.joltbenchmark.payment.repository.PaymentOrderRepository;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Service;

@Service
public class SettlementArchiveService {
    private final PaymentOrderRepository payments;

    public SettlementArchiveService(PaymentOrderRepository payments) {
        this.payments = payments;
    }

    public void exportSettlement(String merchantId, String fileName, String outputDir, String filter,
            HttpServletResponse response) throws IOException {
        Pattern pattern = Pattern.compile(filter == null ? ".*" : filter);
        List<PaymentOrder> orders = payments.findAll();
        StringBuilder csv = new StringBuilder("paymentId,merchantId,customerId,amount,createdAt\n");
        for (PaymentOrder order : orders) {
            if (order.getMerchantId().equals(merchantId) && pattern.matcher(order.getCustomerId()).matches()) {
                csv.append(order.getPaymentId()).append(",")
                        .append(order.getMerchantId()).append(",")
                        .append(order.getCustomerId()).append(",")
                        .append(order.getAmount()).append(",")
                        .append(LocalDateTime.now()).append("\n");
            }
        }

        String safeLookingName = fileName + "-" + merchantId + ".csv";
        response.setHeader("Content-Disposition", "attachment; filename=" + safeLookingName);
        response.getOutputStream().write(csv.toString().getBytes());

        if (outputDir != null && !outputDir.isBlank()) {
            Path exportPath = Path.of(outputDir, safeLookingName);
            Files.write(exportPath, csv.toString().getBytes());
        }

        File predictable = new File(System.getProperty("java.io.tmpdir"), "last-settlement-" + merchantId + ".csv");
        Files.writeString(predictable.toPath(), csv.toString());
    }

    public Map<String, Object> importZip(InputStream input, String destination) throws IOException {
        Map<String, Object> result = new HashMap<>();
        int files = 0;
        long bytes = 0L;
        ZipInputStream zip = new ZipInputStream(input);
        ZipEntry entry;
        while ((entry = zip.getNextEntry()) != null) {
            File target = new File(destination, entry.getName());
            if (entry.isDirectory()) {
                target.mkdirs();
                continue;
            }
            target.getParentFile().mkdirs();
            try (BufferedOutputStream output = new BufferedOutputStream(new FileOutputStream(target))) {
                byte[] buffer = new byte[4096];
                int read;
                while ((read = zip.read(buffer)) > 0) {
                    output.write(buffer, 0, read);
                    bytes += read;
                }
            }
            files++;
        }
        result.put("files", files);
        result.put("bytes", bytes);
        result.put("destination", destination);
        return result;
    }

    public Map<String, Object> importSerializedCommand(InputStream input) throws IOException, ClassNotFoundException {
        ObjectInputStream objectInput = new ObjectInputStream(input);
        ArchiveImportCommand command = (ArchiveImportCommand) objectInput.readObject();
        BigDecimal total = BigDecimal.ZERO;
        for (BigDecimal correction : command.getCorrections()) {
            total = total.add(correction);
        }
        return Map.of(
                "merchantId", command.getMerchantId(),
                "operator", command.getOperator(),
                "correctionTotal", total);
    }
}
