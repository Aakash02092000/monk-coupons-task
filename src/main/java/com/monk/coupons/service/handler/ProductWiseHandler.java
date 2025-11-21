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
public class ProductWiseHandler implements CouponHandler {
    @Override
    public boolean supports(Coupon coupon) {
        return "PRODUCT_WISE".equalsIgnoreCase(coupon.getType());
    }

    @Override
    public Optional<ApplicableCouponResponse> computeDiscount(Coupon coupon, CartDto cart) {
        try {
            JsonNode node = JsonUtils.mapper().readTree(coupon.getDetailsJson());
            long productId = node.path("product_id").asLong();
            BigDecimal discountPercent = new BigDecimal(node.path("discount_percent").asText("0"));

            BigDecimal discount = cart.getItems().stream()
                .filter(i -> i.getProductId() == productId)
                .map(i -> i.getPrice().multiply(new BigDecimal(i.getQuantity())).multiply(discountPercent).divide(new BigDecimal(100)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

            if (discount.compareTo(BigDecimal.ZERO) > 0) {
                ApplicableCouponResponse r = new ApplicableCouponResponse();
                r.setCouponId(coupon.getId());
                r.setCode(coupon.getCode());
                r.setType(coupon.getType());
                r.setDiscountAmount(discount);
                return Optional.of(r);
            }
        } catch (Exception e) {}
        return Optional.empty();
    }

    @Override
    public Optional<CartDto> applyCoupon(Coupon coupon, CartDto cart) {
        Optional<ApplicableCouponResponse> opt = computeDiscount(coupon, cart);
        if (opt.isEmpty()) return Optional.empty();
        try {
            JsonNode node = JsonUtils.mapper().readTree(coupon.getDetailsJson());
            long productId = node.path("product_id").asLong();
            BigDecimal discountPercent = new BigDecimal(node.path("discount_percent").asText("0"));

            for (CartItemDto item : cart.getItems()) {
                if (item.getProductId() == productId) {
                    BigDecimal itemDiscount = item.getPrice()
                            .multiply(new BigDecimal(item.getQuantity()))
                            .multiply(discountPercent)
                            .divide(new BigDecimal(100));
                    item.setTotalDiscount(item.getTotalDiscount().add(itemDiscount));
                }
            }
            return Optional.of(cart);
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
