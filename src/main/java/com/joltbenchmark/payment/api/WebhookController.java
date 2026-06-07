package com.joltbenchmark.payment.api;

import com.joltbenchmark.payment.api.dto.WebhookRequest;
import com.joltbenchmark.payment.api.dto.WebhookResponse;
import com.joltbenchmark.payment.service.WebhookService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {
    private final WebhookService webhooks;

    public WebhookController(WebhookService webhooks) {
        this.webhooks = webhooks;
    }

    @PostMapping("/payment-provider")
    WebhookResponse process(@Valid @RequestBody WebhookRequest request,
            @RequestHeader(value = "X-Provider-Signature", required = false) String signature) {
        return webhooks.process(request, signature);
    }
}
