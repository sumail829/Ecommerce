package com.suman.ecommerce.order;

public enum OrderStatus {
    PENDING,     // order placed, waiting for payment
    SUCCESS,      // 1. payment succeeded
    FAILED,      // 2. payment failed
    CANCELLED    // customer cancelled before paying
}