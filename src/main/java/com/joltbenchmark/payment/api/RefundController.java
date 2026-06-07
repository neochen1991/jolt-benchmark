package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.CreateRefundRequest;
import com.joltbenchmark.payment.api.dto.RefundResponse;
import com.joltbenchmark.payment.service.OperationResult;
import com.joltbenchmark.payment.service.RefundService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/refunds")
public class RefundController {
    private final RefundService refunds;

    public RefundController(RefundService refunds) {
        this.refunds = refunds;
    }

    @PostMapping
    ResponseEntity<RefundResponse> create(@Valid @RequestBody CreateRefundRequest request) {
        OperationResult<RefundResponse> result = refunds.createRefund(request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.value());
    }

    @GetMapping("/{refundId}")
    RefundResponse get(@PathVariable String refundId) {
        return RefundResponse.from(refunds.getRefund(refundId));
    }
}
