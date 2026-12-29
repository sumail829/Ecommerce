package com.suman.ecommerce.order;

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

    public OrderService(OrderRepository orders, OrderItemRepository items,
                        ProductRepository products) {
        this.orders = orders;
        this.items = items;
        this.products = products;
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

    public List<OrderResponse> list(Long userId) {
        return orders.findByUserId(userId).stream().map(this::toResponse).toList();
    }

    private OrderResponse toResponse(Order order) {
        return new OrderResponse(order.getId(), order.getStatus(), order.getTotal());
    }
}