package com.monk.coupons.service.handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.monk.coupons.model.dto.ApplicableCouponResponse;
import com.monk.coupons.model.dto.CartDto;
import com.monk.coupons.model.dto.CartItemDto;
import com.monk.coupons.model.entity.Coupon;
import com.monk.coupons.util.JsonUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Optional;

@Component
public class CartWiseHandler implements CouponHandler {
    @Override
    public boolean supports(Coupon coupon) {
        return "CART_WISE".equalsIgnoreCase(coupon.getType());
    }

    @Override
    public Optional<ApplicableCouponResponse> computeDiscount(Coupon coupon, CartDto cart) {
        try {
            JsonNode node = JsonUtils.mapper().readTree(coupon.getDetailsJson());
            BigDecimal threshold = new BigDecimal(node.path("threshold").asText("0"));
            BigDecimal discountPercent = new BigDecimal(node.path("discount_percent").asText("0"));

            BigDecimal cartTotal = cart.getItems().stream()
                    .map(i -> i.getPrice().multiply(new BigDecimal(i.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (cartTotal.compareTo(threshold) > 0) {
                BigDecimal discount = cartTotal.multiply(discountPercent).divide(new BigDecimal(100));
                ApplicableCouponResponse r = new ApplicableCouponResponse();
                r.setCouponId(coupon.getId());
                r.setCode(coupon.getCode());
                r.setType(coupon.getType());
                r.setDiscountAmount(discount);
                return Optional.of(r);
            }
        } catch (Exception e) {
            // log
        }
        return Optional.empty();
    }

    @Override
    public Optional<CartDto> applyCoupon(Coupon coupon, CartDto cart) {
        Optional<ApplicableCouponResponse> opt = computeDiscount(coupon, cart);
        if (opt.isEmpty()) return Optional.empty();
        BigDecimal discount = opt.get().getDiscountAmount();

        BigDecimal cartTotal = cart.getItems().stream()
                .map(i -> i.getPrice().multiply(new BigDecimal(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (cartTotal.compareTo(BigDecimal.ZERO) == 0) return Optional.empty();

        for (CartItemDto item : cart.getItems()) {
            BigDecimal itemTotal = item.getPrice().multiply(new BigDecimal(item.getQuantity()));
            BigDecimal itemShare = itemTotal.divide(cartTotal, 10, BigDecimal.ROUND_HALF_UP).multiply(discount);
            item.setTotalDiscount(item.getTotalDiscount().add(itemShare));
        }
        return Optional.of(cart);
    }
}
