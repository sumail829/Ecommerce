package com.suman.ecommerce.product;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private BigDecimal price;
    private int stock;

    @Version   // helps when two buyers want the last item
    private long version;

    protected Product() {}

    public Long getId() { return id; }
    public String getName() { return name; }
    public BigDecimal getPrice() { return price; }
    public int getStock() { return stock; }

    public void reduceStock(int quantity) {
        if (quantity<=0) {
    throw new IllegalArgumentException("Quantity must be at least 1");
    }
    if(stock<quantity){
        throw new IllegalStateException("Not enough stock");
         }
    stock=stock-quantity;
    }
}   