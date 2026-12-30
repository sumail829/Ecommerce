package com.suman.ecommerce.order;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Enumerated(EnumType.STRING)   // save the name, such as "PENDING"
    private OrderStatus status;

    private BigDecimal total;

    @Column(name = "created_at")
    private Instant createdAt;

    protected Order() {}

    public Order(Long userId, BigDecimal total) {
        this.userId = userId;
        this.total = total;
        this.status = OrderStatus.PENDING;    // 1. how does a new order start?
        this.createdAt = Instant.now();
    }

    public void markPaid() {
        if (status != OrderStatus.PENDING) {  // 2. from which state can it be paid?
            throw new IllegalStateException("Order cannot be paid");
        }
        status = OrderStatus.SUCCESS;         // 3. what does it become?
    }
    public void cancel(){
        if(status!=OrderStatus.PENDING){
            throw new IllegalStateException("Only pending orders can be cancelled");
        }
        status=OrderStatus.CANCELLED;
    }
    public void markFailed(){
        if(status!=OrderStatus.PENDING){
            throw new IllegalStateException("Only pending orders can be failed");
        }
        status=OrderStatus.FAILED;
    }
    public void addAmount(BigDecimal amount) { total = total.add(amount); }

    public Long getId() { return id; }
    public OrderStatus getStatus() { return status; }
    public BigDecimal getTotal() { return total; }
    public Long getUserId() { return userId; }
}