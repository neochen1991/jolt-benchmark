package com.joltbenchmark.payment;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class PaymentFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createsAndConfirmsPaymentOrder() throws Exception {
        String paymentJson = """
            {
              "merchantId": "merchant-demo",
              "customerId": "customer-1001",
              "amount": 128.50,
              "currency": "CNY",
              "paymentMethod": "WALLET",
              "clientOrderNo": "client-order-1001",
              "idempotencyKey": "pay-idem-1001",
              "description": "course package"
            }
            """;

        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(paymentJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.paymentId").isNotEmpty())
            .andExpect(jsonPath("$.status", is("CREATED")))
            .andExpect(jsonPath("$.amount", is(128.50)));

        mockMvc.perform(post("/api/payments/pay-idem-1001/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "operatorId": "cashier-1",
                      "clientIp": "10.0.0.5"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.paymentId", is("pay-idem-1001")))
            .andExpect(jsonPath("$.status", is("PAID")));

        mockMvc.perform(get("/api/accounts/merchant-demo/transactions"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].type", is("DEBIT")))
            .andExpect(jsonPath("$[0].amount", is(128.50)));
    }

    @Test
    void returnsExistingPaymentForRepeatedIdempotencyKey() throws Exception {
        String paymentJson = """
            {
              "merchantId": "merchant-demo",
              "customerId": "customer-2001",
              "amount": 55.00,
              "currency": "CNY",
              "paymentMethod": "BANK_CARD",
              "clientOrderNo": "client-order-2001",
              "idempotencyKey": "pay-idem-2001"
            }
            """;

        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(paymentJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.paymentId", is("pay-idem-2001")))
            .andExpect(jsonPath("$.status", is("CREATED")));

        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(paymentJson.replace("55.00", "65.00")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.paymentId", is("pay-idem-2001")))
            .andExpect(jsonPath("$.amount", is(55.00)));
    }

    @Test
    void rejectsPaymentWhenMerchantBalanceIsInsufficient() throws Exception {
        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "merchantId": "merchant-small",
                      "customerId": "customer-3001",
                      "amount": 9999.99,
                      "currency": "CNY",
                      "paymentMethod": "WALLET",
                      "clientOrderNo": "client-order-3001",
                      "idempotencyKey": "pay-idem-3001"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.paymentId", is("pay-idem-3001")));

        mockMvc.perform(post("/api/payments/pay-idem-3001/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "operatorId": "cashier-2",
                      "clientIp": "10.0.0.9"
                    }
                    """))
            .andExpect(status().isUnprocessableEntity())
            .andExpect(jsonPath("$.message", is("Insufficient merchant balance")));
    }

    @Test
    void createsRefundForPaidPayment() throws Exception {
        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "merchantId": "merchant-demo",
                      "customerId": "customer-4001",
                      "amount": 30.00,
                      "currency": "CNY",
                      "paymentMethod": "WALLET",
                      "clientOrderNo": "client-order-4001",
                      "idempotencyKey": "pay-idem-4001"
                    }
                    """))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/payments/pay-idem-4001/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "operatorId": "cashier-3",
                      "clientIp": "10.0.0.7"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("PAID")));

        mockMvc.perform(post("/api/refunds")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "paymentId": "pay-idem-4001",
                      "amount": 12.00,
                      "reason": "partial return",
                      "idempotencyKey": "refund-idem-4001"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.refundId", is("refund-idem-4001")))
            .andExpect(jsonPath("$.status", is("SUCCEEDED")))
            .andExpect(jsonPath("$.amount", is(12.00)));
    }

    @Test
    void storesWebhookAndMarksPaymentAsPaid() throws Exception {
        mockMvc.perform(post("/api/payments")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "merchantId": "merchant-demo",
                      "customerId": "customer-5001",
                      "amount": 42.00,
                      "currency": "CNY",
                      "paymentMethod": "BANK_CARD",
                      "clientOrderNo": "client-order-5001",
                      "idempotencyKey": "pay-idem-5001"
                    }
                    """))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/webhooks/payment-provider")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-Provider-Signature", "test-signature")
                .content("""
                    {
                      "eventId": "evt-5001",
                      "paymentId": "pay-idem-5001",
                      "providerTransactionId": "provider-txn-5001",
                      "eventType": "PAYMENT_SUCCEEDED",
                      "amount": 42.00,
                      "rawPayload": "{\\"paymentId\\":\\"pay-idem-5001\\"}"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.processed", is(true)));

        mockMvc.perform(get("/api/payments/pay-idem-5001"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status", is("PAID")))
            .andExpect(jsonPath("$.providerTransactionId", is("provider-txn-5001")));
    }
}
