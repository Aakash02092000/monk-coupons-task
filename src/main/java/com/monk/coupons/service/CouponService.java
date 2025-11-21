package com.monk.coupons.service;

import com.monk.coupons.model.dto.ApplicableCouponResponse;
import com.monk.coupons.model.dto.CartDto;
import com.monk.coupons.model.dto.CreateCouponRequest;
import com.monk.coupons.model.entity.Coupon;
import com.monk.coupons.repository.CouponRepository;
import com.monk.coupons.service.handler.CouponHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponService {
    private final CouponRepository couponRepository;
    private final List<CouponHandler> handlers;

    public Coupon createCoupon(CreateCouponRequest req) {
        Coupon c = new Coupon();
        c.setCode(req.getCode());
        c.setType(req.getType());
        c.setDetailsJson(req.getDetailsJson());
        if (req.getExpiresAt() != null) {
            c.setExpiresAt(Instant.parse(req.getExpiresAt()));
        }
        return couponRepository.save(c);
    }

    public List<Coupon> getAll() { return couponRepository.findAll(); }

    public Optional<Coupon> getById(Long id) { return couponRepository.findById(id); }

    public void delete(Long id) { couponRepository.deleteById(id); }

    public Optional<Coupon> update(Long id, CreateCouponRequest req) {
        return couponRepository.findById(id).map(existing -> {
            existing.setCode(req.getCode());
            existing.setType(req.getType());
            existing.setDetailsJson(req.getDetailsJson());
            if (req.getExpiresAt() != null) existing.setExpiresAt(Instant.parse(req.getExpiresAt()));
            existing.setUpdatedAt(Instant.now());
            return couponRepository.save(existing);
        });
    }

    public List<ApplicableCouponResponse> applicableCoupons(CartDto cart) {
        List<Coupon> coupons = couponRepository.findAll().stream()
                .filter(c -> Boolean.TRUE.equals(c.getActive()))
                .collect(Collectors.toList());

        List<ApplicableCouponResponse> res = new ArrayList<>();
        for (Coupon coupon : coupons) {
            if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(Instant.now())) continue;
            for (CouponHandler h : handlers) {
                if (h.supports(coupon)) {
                    h.computeDiscount(coupon, cart).ifPresent(res::add);
                }
            }
        }
        return res;
    }

    public Optional<CartDto> applyCoupon(Long couponId, CartDto cart) {
        Optional<Coupon> oc = couponRepository.findById(couponId);
        if (oc.isEmpty() || !oc.get().getActive()) return Optional.empty();
        Coupon coupon = oc.get();
        if (coupon.getExpiresAt() != null && coupon.getExpiresAt().isBefore(Instant.now())) return Optional.empty();

        for (CouponHandler h : handlers) {
            if (h.supports(coupon)) {
                return h.applyCoupon(coupon, cart);
            }
        }
        return Optional.empty();
    }
}
