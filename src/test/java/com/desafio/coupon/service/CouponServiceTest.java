package com.desafio.coupon.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.desafio.coupon.domain.Coupon;
import com.desafio.coupon.dto.CouponResponse;
import com.desafio.coupon.dto.CreateCouponRequest;
import com.desafio.coupon.dto.UpdateCouponRequest;
import com.desafio.coupon.exception.BusinessException;
import com.desafio.coupon.exception.ResourceNotFoundException;
import com.desafio.coupon.repository.CouponRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
class CouponServiceTest {

    @Mock
    private CouponRepository couponRepository;

    @InjectMocks
    private CouponService couponService;

    @Test
    void shouldCreateCouponWhenCodeIsAvailable() {
        CreateCouponRequest request = new CreateCouponRequest(
                "ab-12@c3",
                new BigDecimal("20"),
                LocalDate.now().plusDays(10)
        );
        when(couponRepository.findByCode("AB12C3")).thenReturn(Optional.empty());
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CouponResponse response = couponService.create(request);

        assertThat(response.code()).isEqualTo("AB12C3");
        assertThat(response.discountValue()).isEqualByComparingTo("20.00");
        verify(couponRepository).save(any(Coupon.class));
    }

    @Test
    void shouldRejectCreateWhenCodeAlreadyExists() {
        CreateCouponRequest request = new CreateCouponRequest(
                "ABC123",
                new BigDecimal("20"),
                LocalDate.now().plusDays(10)
        );
        Coupon existingCoupon = Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        when(couponRepository.findByCode("ABC123")).thenReturn(Optional.of(existingCoupon));

        assertThatThrownBy(() -> couponService.create(request))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Coupon code already exists");

        verify(couponRepository, never()).save(any(Coupon.class));
    }

    @Test
    void shouldListCoupons() {
        Coupon coupon = Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        when(couponRepository.findAll()).thenReturn(List.of(coupon));

        List<CouponResponse> response = couponService.findAll();

        assertThat(response).hasSize(1);
        assertThat(response.get(0).code()).isEqualTo("ABC123");
    }

    @Test
    void shouldUpdateCouponWhenCodeBelongsToSameCoupon() {
        Coupon coupon = Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        ReflectionTestUtils.setField(coupon, "id", 1L);
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));
        when(couponRepository.findByCode("ABC123")).thenReturn(Optional.of(coupon));
        when(couponRepository.save(any(Coupon.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CouponResponse response = couponService.update(
                1L,
                new UpdateCouponRequest("ABC123", new BigDecimal("12.5"), LocalDate.now().plusDays(8))
        );

        assertThat(response.code()).isEqualTo("ABC123");
        assertThat(response.discountValue()).isEqualByComparingTo("12.50");
    }

    @Test
    void shouldDeleteCoupon() {
        Coupon coupon = Coupon.create("ABC123", new BigDecimal("10"), LocalDate.now().plusDays(5));
        when(couponRepository.findById(1L)).thenReturn(Optional.of(coupon));

        couponService.delete(1L);

        assertThat(coupon.isDeleted()).isTrue();
        verify(couponRepository).save(coupon);
    }

    @Test
    void shouldRejectDeleteWhenCouponDoesNotExist() {
        when(couponRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> couponService.delete(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Coupon not found");

        verify(couponRepository, never()).save(any(Coupon.class));
    }
}
