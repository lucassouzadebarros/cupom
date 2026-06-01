package com.desafio.coupon.service;

import com.desafio.coupon.domain.Coupon;
import com.desafio.coupon.dto.CouponResponse;
import com.desafio.coupon.dto.CreateCouponRequest;
import com.desafio.coupon.dto.UpdateCouponRequest;
import com.desafio.coupon.exception.BusinessException;
import com.desafio.coupon.exception.ResourceNotFoundException;
import com.desafio.coupon.repository.CouponRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    @Transactional
    public CouponResponse create(CreateCouponRequest request) {
        Coupon coupon = Coupon.create(request.code(), request.discountValue(), request.expirationDate());
        ensureCodeIsAvailable(coupon.getCode(), null);
        return CouponResponse.from(couponRepository.save(coupon));
    }

    @Transactional(readOnly = true)
    public List<CouponResponse> findAll() {
        return couponRepository.findAll()
                .stream()
                .map(CouponResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public CouponResponse findById(Long id) {
        return CouponResponse.from(findActiveCouponById(id));
    }

    @Transactional
    public CouponResponse update(Long id, UpdateCouponRequest request) {
        Coupon coupon = findActiveCouponById(id);
        coupon.update(request.code(), request.discountValue(), request.expirationDate());
        ensureCodeIsAvailable(coupon.getCode(), coupon.getId());
        return CouponResponse.from(couponRepository.save(coupon));
    }

    @Transactional
    public void delete(Long id) {
        Coupon coupon = findActiveCouponById(id);
        coupon.delete();
        couponRepository.save(coupon);
    }

    private Coupon findActiveCouponById(Long id) {
        return couponRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Coupon not found"));
    }

    private void ensureCodeIsAvailable(String code, Long currentCouponId) {
        couponRepository.findByCode(code)
                .filter(existingCoupon -> currentCouponId == null || !Objects.equals(existingCoupon.getId(), currentCouponId))
                .ifPresent(existingCoupon -> {
                    throw new BusinessException("Coupon code already exists");
                });
    }
}
