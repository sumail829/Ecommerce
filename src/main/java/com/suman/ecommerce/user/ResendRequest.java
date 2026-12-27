package com.suman.ecommerce.user;

import jakarta.validation.constraints.*;

public record ResendRequest(@NotBlank String email) {}