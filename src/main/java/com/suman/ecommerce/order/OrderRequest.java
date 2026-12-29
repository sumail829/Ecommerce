package com.suman.ecommerce.order;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.List;

public record OrderRequest(@NotEmpty List<@Valid Item> items) {
    public record Item(@NotNull Long productId, @Min(1) int quantity) {}
}