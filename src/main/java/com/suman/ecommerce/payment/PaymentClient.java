package com.suman.ecommerce.payment;

import java.math.BigDecimal;
import java.time.Duration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PaymentClient {

    public record PaymentRequest(Long orderId, BigDecimal amount) {}
    public record PaymentResult(Long id, String status) {}

    private final RestClient client;

    public PaymentClient() {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(2));  // give up connecting
        factory.setReadTimeout(Duration.ofSeconds(5));     // give up waiting

        this.client = RestClient.builder()
            .baseUrl("http://localhost:8081")
            .requestFactory(factory)
            .build();
    }

    public PaymentResult create(Long orderId, BigDecimal amount, String key) {
        return client.post()                        // 1. same HTTP method as in Postman
            .uri("/payments")
            .header("Idempotency-Key", key)                    // 2. which header did you send?
            .body(new PaymentRequest(orderId, amount))
            .retrieve()
            .body(PaymentResult.class);
    }
}