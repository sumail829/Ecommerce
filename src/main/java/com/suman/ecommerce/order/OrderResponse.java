package com.suman.ecommerce.order;

import java.math.BigDecimal;

public record OrderResponse(Long id, OrderStatus status, BigDecimal total) {}