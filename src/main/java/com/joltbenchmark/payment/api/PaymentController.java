package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.ConfirmPaymentRequest;
import com.joltbenchmark.payment.api.dto.CreatePaymentRequest;
import com.joltbenchmark.payment.api.dto.PaymentResponse;
import com.joltbenchmark.payment.service.OperationResult;
import com.joltbenchmark.payment.service.PaymentService;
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
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentService payments;

    public PaymentController(PaymentService payments) {
        this.payments = payments;
    }

    @PostMapping
    ResponseEntity<PaymentResponse> create(@Valid @RequestBody CreatePaymentRequest request) {
        OperationResult<PaymentResponse> result = payments.createPayment(request);
        return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.value());
    }

    @PostMapping("/{paymentId}/confirm")
    PaymentResponse confirm(@PathVariable String paymentId, @Valid @RequestBody ConfirmPaymentRequest request) {
        return payments.confirmPayment(paymentId, request);
    }

    @GetMapping("/{paymentId}")
    PaymentResponse get(@PathVariable String paymentId) {
        return PaymentResponse.from(payments.getPayment(paymentId));
    }
}
