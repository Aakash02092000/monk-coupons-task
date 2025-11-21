package com.monk.coupons.service.handler;

import com.monk.coupons.model.entity.Coupon;
import com.monk.coupons.model.dto.ApplicableCouponResponse;
import com.monk.coupons.model.dto.CartDto;

import java.util.Optional;

public interface CouponHandler {
    boolean supports(Coupon coupon);
    Optional<ApplicableCouponResponse> computeDiscount(Coupon coupon, CartDto cart);
    Optional<CartDto> applyCoupon(Coupon coupon, CartDto cart);
}
