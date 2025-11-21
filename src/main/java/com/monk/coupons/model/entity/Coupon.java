package com.monk.coupons.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "COUPONS")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String code;

    @Column(name = "TYPE", nullable = false)
    private String type; // store CouponType.name()

    @Lob
    @Column(name = "DETAILS_JSON")
    private String detailsJson;

    @Column(name = "EXPIRES_AT")
    private Instant expiresAt;

    @Column(name = "ACTIVE")
    private Boolean active = true;

    @Column(name = "CREATED_AT")
    private Instant createdAt = Instant.now();

    @Column(name = "UPDATED_AT")
    private Instant updatedAt = Instant.now();
}
