package com.suman.ecommerce.user;

import jakarta.validation.constraints.*;

public record VerifyRequest(
    @NotBlank String email,
    @NotBlank @Pattern(regexp = "\\d{6}", message = "OTP must be 6 digits") String otp
) {}