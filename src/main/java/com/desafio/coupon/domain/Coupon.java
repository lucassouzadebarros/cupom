package com.desafio.coupon.domain;

import com.desafio.coupon.exception.BusinessException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

@Entity
@Table(
        name = "coupons",
        indexes = {
                @Index(name = "idx_coupons_code", columnList = "code")
        }
)
@SQLDelete(sql = "UPDATE coupons SET deleted = true, updated_at = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction("deleted = false")
public class Coupon {

    private static final int CODE_LENGTH = 6;
    private static final BigDecimal MIN_DISCOUNT = new BigDecimal("0.01");
    private static final BigDecimal MAX_DISCOUNT = new BigDecimal("100.00");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = CODE_LENGTH)
    private String code;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discountValue;

    @Column(nullable = false)
    private LocalDate expirationDate;

    @Column(nullable = false)
    private boolean deleted;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    protected Coupon() {
    }

    private Coupon(String code, BigDecimal discountValue, LocalDate expirationDate) {
        this.code = code;
        this.discountValue = normalizeDiscount(discountValue);
        this.expirationDate = expirationDate;
        this.deleted = false;
    }

    public static Coupon create(String code, BigDecimal discountValue, LocalDate expirationDate) {
        String sanitizedCode = sanitizeCode(code);
        validateDiscountValue(discountValue);
        validateExpirationDate(expirationDate);
        return new Coupon(sanitizedCode, discountValue, expirationDate);
    }

    public void update(String code, BigDecimal discountValue, LocalDate expirationDate) {
        ensureNotDeleted();
        this.code = sanitizeCode(code);
        validateDiscountValue(discountValue);
        validateExpirationDate(expirationDate);
        this.discountValue = normalizeDiscount(discountValue);
        this.expirationDate = expirationDate;
    }

    public void delete() {
        if (this.deleted) {
            throw new BusinessException("Coupon already deleted");
        }
        this.deleted = true;
    }

    private static String sanitizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new BusinessException("Coupon code is required");
        }

        String sanitized = code
                .replaceAll("[^a-zA-Z0-9]", "")
                .toUpperCase(Locale.ROOT);

        if (sanitized.length() != CODE_LENGTH) {
            throw new BusinessException("Coupon code must contain exactly 6 alphanumeric characters");
        }

        return sanitized;
    }

    private static void validateDiscountValue(BigDecimal discountValue) {
        if (discountValue == null) {
            throw new BusinessException("Discount value is required");
        }

        if (discountValue.compareTo(MIN_DISCOUNT) < 0 || discountValue.compareTo(MAX_DISCOUNT) > 0) {
            throw new BusinessException("Discount value must be between 0.01 and 100.00");
        }
    }

    private static void validateExpirationDate(LocalDate expirationDate) {
        if (expirationDate == null) {
            throw new BusinessException("Expiration date is required");
        }

        if (expirationDate.isBefore(LocalDate.now())) {
            throw new BusinessException("Expiration date cannot be in the past");
        }
    }

    private static BigDecimal normalizeDiscount(BigDecimal discountValue) {
        return discountValue.setScale(2, RoundingMode.HALF_UP);
    }

    private void ensureNotDeleted() {
        if (this.deleted) {
            throw new BusinessException("Deleted coupon cannot be changed");
        }
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public BigDecimal getDiscountValue() {
        return discountValue;
    }

    public LocalDate getExpirationDate() {
        return expirationDate;
    }

    public boolean isDeleted() {
        return deleted;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
