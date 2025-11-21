package com.monk.coupons.service.handler;

import com.fasterxml.jackson.databind.JsonNode;
import com.monk.coupons.model.dto.ApplicableCouponResponse;
import com.monk.coupons.model.dto.CartDto;
import com.monk.coupons.model.dto.CartItemDto;
import com.monk.coupons.model.entity.Coupon;
import com.monk.coupons.util.JsonUtils;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class BxGyHandler implements CouponHandler {

    @Override
    public boolean supports(Coupon coupon) {
        return "BXGY".equalsIgnoreCase(coupon.getType());
    }

    @Override
    public Optional<ApplicableCouponResponse> computeDiscount(Coupon coupon, CartDto cart) {
        JsonNode node;
        try {
            node = JsonUtils.mapper().readTree(coupon.getDetailsJson());
        } catch (Exception e) { return Optional.empty(); }

        Map<Long, Integer> buyReq = new HashMap<>();
        for (JsonNode n : node.path("buy_products")) {
            buyReq.put(n.path("product_id").asLong(), n.path("quantity").asInt());
        }
        Map<Long, Integer> getReq = new LinkedHashMap<>();
        for (JsonNode n : node.path("get_products")) {
            getReq.put(n.path("product_id").asLong(), n.path("quantity").asInt());
        }
        int repetitionLimit = node.path("repetition_limit").asInt(Integer.MAX_VALUE);

        int timesPossible = Integer.MAX_VALUE;

        for (Map.Entry<Long, Integer> e : buyReq.entrySet()) {
            long pid = e.getKey();
            int requiredQty = e.getValue();
            int available = cart.getItems().stream()
                    .filter(i -> i.getProductId() == pid)
                    .mapToInt(CartItemDto::getQuantity)
                    .sum();
            if (requiredQty == 0) continue;
            timesPossible = Math.min(timesPossible, available / requiredQty);
        }
        if (timesPossible == Integer.MAX_VALUE) timesPossible = 0;
        int times = Math.min(timesPossible, repetitionLimit);
        if (times <= 0) return Optional.empty();

        BigDecimal discount = BigDecimal.ZERO;
        for (Map.Entry<Long,Integer> g : getReq.entrySet()) {
            long getPid = g.getKey();
            int getQtyPer = g.getValue();
            int totalToMakeFree = times * getQtyPer;
            List<CartItemDto> matches = cart.getItems().stream()
                    .filter(i -> i.getProductId() == getPid)
                    .collect(Collectors.toList());
            int availableInCart = matches.stream().mapToInt(CartItemDto::getQuantity).sum();
            int freeQty = Math.min(availableInCart, totalToMakeFree);
            if (freeQty > 0) {
                int remaining = freeQty;
                for (CartItemDto item : matches) {
                    if (remaining <= 0) break;
                    int apply = Math.min(remaining, item.getQuantity());
                    discount = discount.add(item.getPrice().multiply(new BigDecimal(apply)));
                    remaining -= apply;
                }
            }
        }

        if (discount.compareTo(BigDecimal.ZERO) > 0) {
            ApplicableCouponResponse r = new ApplicableCouponResponse();
            r.setCouponId(coupon.getId());
            r.setCode(coupon.getCode());
            r.setType(coupon.getType());
            r.setDiscountAmount(discount);
            return Optional.of(r);
        }
        return Optional.empty();
    }

    @Override
    public Optional<CartDto> applyCoupon(Coupon coupon, CartDto cart) {
        Optional<ApplicableCouponResponse> computed = computeDiscount(coupon, cart);
        if (computed.isEmpty()) return Optional.empty();

        try {
            JsonNode node = JsonUtils.mapper().readTree(coupon.getDetailsJson());
            Map<Long, Integer> buyReq = new HashMap<>();
            for (JsonNode n : node.path("buy_products")) {
                buyReq.put(n.path("product_id").asLong(), n.path("quantity").asInt());
            }
            Map<Long, Integer> getReq = new LinkedHashMap<>();
            for (JsonNode n : node.path("get_products")) {
                getReq.put(n.path("product_id").asLong(), n.path("quantity").asInt());
            }
            int repetitionLimit = node.path("repetition_limit").asInt(Integer.MAX_VALUE);

            int timesPossible = Integer.MAX_VALUE;
            for (Map.Entry<Long, Integer> e : buyReq.entrySet()) {
                long pid = e.getKey();
                int requiredQty = e.getValue();
                int available = cart.getItems().stream()
                        .filter(i -> i.getProductId() == pid)
                        .mapToInt(CartItemDto::getQuantity)
                        .sum();
                timesPossible = Math.min(timesPossible, requiredQty==0?Integer.MAX_VALUE:available / requiredQty);
            }
            if (timesPossible == Integer.MAX_VALUE) timesPossible = 0;
            int times = Math.min(timesPossible, repetitionLimit);
            if (times <= 0) return Optional.empty();

            for (Map.Entry<Long,Integer> entry : getReq.entrySet()) {
                long getPid = entry.getKey();
                int getQtyPer = entry.getValue();
                int totalToMakeFree = times * getQtyPer;
                List<CartItemDto> matches = cart.getItems().stream()
                        .filter(i -> i.getProductId() == getPid)
                        .collect(Collectors.toList());
                int remaining = Math.min(totalToMakeFree, matches.stream().mapToInt(CartItemDto::getQuantity).sum());
                for (CartItemDto item : matches) {
                    if (remaining <= 0) break;
                    int apply = Math.min(item.getQuantity(), remaining);
                    BigDecimal discount = item.getPrice().multiply(new java.math.BigDecimal(apply));
                    item.setTotalDiscount(item.getTotalDiscount().add(discount));
                    remaining -= apply;
                }
            }
            return Optional.of(cart);
        } catch (Exception ex) {
            return Optional.empty();
        }
    }
}
