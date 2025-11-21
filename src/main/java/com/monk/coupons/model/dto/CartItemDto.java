package com.monk.coupons.model.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartItemDto {
    private Long productId;
    private Integer quantity;
    private BigDecimal price;
    private BigDecimal totalDiscount = BigDecimal.ZERO;
}
