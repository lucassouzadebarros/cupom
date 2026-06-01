package com.desafio.coupon.dto;

import com.desafio.coupon.domain.Coupon;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record CouponResponse(
        Long id,
        String code,
        BigDecimal discountValue,
        LocalDate expirationDate,
        boolean deleted,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static CouponResponse from(Coupon coupon) {
        return new CouponResponse(
                coupon.getId(),
                coupon.getCode(),
                coupon.getDiscountValue(),
                coupon.getExpirationDate(),
                coupon.isDeleted(),
                coupon.getCreatedAt(),
                coupon.getUpdatedAt()
        );
    }
}
