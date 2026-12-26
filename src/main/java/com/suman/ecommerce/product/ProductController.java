package com.suman.ecommerce.product;

import java.math.BigDecimal;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProductController {

    @GetMapping("/products")
    public List<Product> list() {
        return List.of(
                new Product("Keyboard", new BigDecimal("1500")),
                new Product("Mouse", new BigDecimal("700"))
        );
    }
}