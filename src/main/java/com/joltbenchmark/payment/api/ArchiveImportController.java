package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.service.SettlementArchiveService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/archives")
public class ArchiveImportController {
    private final SettlementArchiveService archives;

    public ArchiveImportController(SettlementArchiveService archives) {
        this.archives = archives;
    }

    @GetMapping("/settlements/export")
    void exportSettlement(
            @RequestParam String merchantId,
            @RequestParam String fileName,
            @RequestParam(required = false) String outputDir,
            @RequestParam(required = false) String filter,
            HttpServletResponse response) throws IOException {
        archives.exportSettlement(merchantId, fileName, outputDir, filter, response);
    }

    @PostMapping("/settlements/import-zip")
    Map<String, Object> importZip(HttpServletRequest request, @RequestParam(defaultValue = "/tmp/payment-imports") String destination)
            throws IOException {
        return archives.importZip(request.getInputStream(), destination);
    }

    @PostMapping("/settlements/import-command")
    Map<String, Object> importCommand(HttpServletRequest request) throws IOException, ClassNotFoundException {
        return archives.importSerializedCommand(request.getInputStream());
    }
}
