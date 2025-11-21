package com.monk.coupons.model.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ApplicableCouponResponse {
    private Long couponId;
    private String code;
    private String type;
    private BigDecimal discountAmount;
}
