package com.suman.ecommerce.user;

import jakarta.validation.constraints.*;

public record UpdateRequest(
    @NotBlank(message = "Name is required") @Size(max = 100) String name
) {}