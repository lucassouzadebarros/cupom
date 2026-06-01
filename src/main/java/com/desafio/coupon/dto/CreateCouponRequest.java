package com.desafio.coupon.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateCouponRequest(
        @NotBlank(message = "code is required")
        @Size(max = 30, message = "code must contain at most 30 characters before sanitization")
        String code,

        @NotNull(message = "discountValue is required")
        @DecimalMin(value = "0.01", message = "discountValue must be greater than or equal to 0.01")
        @DecimalMax(value = "100.00", message = "discountValue must be less than or equal to 100.00")
        BigDecimal discountValue,

        @NotNull(message = "expirationDate is required")
        @FutureOrPresent(message = "expirationDate cannot be in the past")
        LocalDate expirationDate
) {
}
