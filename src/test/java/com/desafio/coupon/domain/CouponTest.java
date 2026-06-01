package com.desafio.coupon.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.desafio.coupon.exception.BusinessException;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class CouponTest {

    @Test
    void shouldCreateCouponWithSanitizedUppercaseCode() {
        Coupon coupon = Coupon.create("ab-12@c3", new BigDecimal("15"), LocalDate.now().plusDays(10));

        assertThat(coupon.getCode()).isEqualTo("AB12C3");
        assertThat(coupon.getDiscountValue()).isEqualByComparingTo("15.00");
        assertThat(coupon.getExpirationDate()).isEqualTo(LocalDate.now().plusDays(10));
        assertThat(coupon.isDeleted()).isFalse();
    }

    @Test
    void shouldRejectCodeWithLessThanSixCharactersAfterSanitization() {
        assertThatThrownBy(() -> Coupon.create("AB-12", new BigDecimal("10"), LocalDate.now().plusDays(1)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Coupon code must contain exactly 6 alphanumeric characters");
    }

    @Test
    void shouldRejectCodeWithMoreThanSixCharactersAfterSanitization() {
        assertThatThrownBy(() -> Coupon.create("ABC-1234", new BigDecimal("10"), LocalDate.now().plusDays(1)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Coupon code must contain exactly 6 alphanumeric characters");
    }

    @Test
    void shouldRejectExpirationDateInThePast() {
        assertThatThrownBy(() -> Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().minusDays(1)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Expiration date cannot be in the past");
    }

    @Test
    void shouldRejectDiscountLowerThanMinimum() {
        assertThatThrownBy(() -> Coupon.create("ABC123", BigDecimal.ZERO, LocalDate.now().plusDays(1)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Discount value must be between 0.01 and 100.00");
    }

    @Test
    void shouldRejectDiscountGreaterThanMaximum() {
        assertThatThrownBy(() -> Coupon.create("ABC123", new BigDecimal("100.01"), LocalDate.now().plusDays(1)))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Discount value must be between 0.01 and 100.00");
    }

    @Test
    void shouldSoftDeleteCoupon() {
        Coupon coupon = Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(1));

        coupon.delete();

        assertThat(coupon.isDeleted()).isTrue();
    }

    @Test
    void shouldRejectDeletingAlreadyDeletedCoupon() {
        Coupon coupon = Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(1));
        coupon.delete();

        assertThatThrownBy(coupon::delete)
                .isInstanceOf(BusinessException.class)
                .hasMessage("Coupon already deleted");
    }

    @Test
    void shouldUpdateCouponWithDomainRules() {
        Coupon coupon = Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(1));

        coupon.update("xy-98@z7", new BigDecimal("25.5"), LocalDate.now().plusDays(15));

        assertThat(coupon.getCode()).isEqualTo("XY98Z7");
        assertThat(coupon.getDiscountValue()).isEqualByComparingTo("25.50");
        assertThat(coupon.getExpirationDate()).isEqualTo(LocalDate.now().plusDays(15));
    }
}
