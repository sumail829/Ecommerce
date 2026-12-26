package com.suman.ecommerce.product;

import java.math.BigDecimal;

public class Product {
    private final String name;
    private final BigDecimal price; // use BigDecimal for money, not double

    public Product(String name, BigDecimal price) {
        this.name = name;
        this.price = price;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }
}