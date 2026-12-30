package com.suman.ecommerce.order;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {
    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse place(@AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody OrderRequest request) {
        return service.place(Long.valueOf(jwt.getSubject()), request);
    }

    @PostMapping("/{id}/pay")
    public com.suman.ecommerce.payment.PaymentClient.PaymentResult pay(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable Long id,
            @RequestHeader("Idempotency-Key") String key) {
        return service.pay(Long.valueOf(jwt.getSubject()), id, key);
    }

    @GetMapping
    public List<OrderResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(Long.valueOf(jwt.getSubject()));
    }

}