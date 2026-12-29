package com.suman.ecommerce.product;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    private final ProductRepository repository;          // 1. what type?

    public ProductController(ProductRepository repository) {
        this.repository = repository;            // 2. what do we store?
    }

    @GetMapping("/products")
    public List<Product> list() {
        return repository.findAll();           // 3. which method gets all rows?
    }
}