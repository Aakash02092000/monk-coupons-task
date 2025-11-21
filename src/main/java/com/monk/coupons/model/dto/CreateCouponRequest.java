package com.monk.coupons.model.dto;

import lombok.Data;

@Data
public class CreateCouponRequest {
    private String code;
    private String type;
    private String detailsJson;
    private String expiresAt; // optional ISO
}
