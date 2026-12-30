package com.suman.ecommerce.order;

import com.suman.ecommerce.payment.PaymentClient;
import com.suman.ecommerce.product.Product;
import com.suman.ecommerce.product.ProductRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;


@Service
public class OrderService {
    private final OrderRepository orders;
    private final OrderItemRepository items;
    private final ProductRepository products;
    private final PaymentClient payments; // new

    public OrderService(OrderRepository orders, OrderItemRepository items,
            ProductRepository products, PaymentClient payments) {
        this.orders = orders;
        this.items = items;
        this.products = products;
        this.payments = payments; // new
    }

    @Transactional // everything succeeds, or nothing is saved
    public OrderResponse place(Long userId, OrderRequest request) {
        Order order = orders.save(new Order(userId, BigDecimal.ZERO));

        for (OrderRequest.Item line : request.items()) {
            Product product = products.findById(line.productId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Product not found"));

            product.reduceStock(line.quantity()); // saved automatically
            OrderItem item = items.save(new OrderItem(order, product, line.quantity()));
            order.addAmount(item.lineTotal());
        }
        return toResponse(order);
    }

    public PaymentClient.PaymentResult pay(Long userId, Long orderId, String key) {
    Order order = orders.findById(orderId)
        .filter(o -> o.getUserId().equals(userId))         // 1. only the owner
        .orElseThrow(() -> new ResponseStatusException(
            HttpStatus.NOT_FOUND, "Order not found"));

    if (order.getStatus() != OrderStatus.PENDING) {         // 2. which orders can be paid?
        throw new IllegalStateException("Order cannot be paid");
    }

    try {
        return payments.create(order.getId(), order.getTotal(), key);
    } catch (org.springframework.web.client.RestClientException e) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,
            "Payment service unavailable, try again");
    }
}

    public List<OrderResponse> list(Long userId) {
        return orders.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotal());
    }
}