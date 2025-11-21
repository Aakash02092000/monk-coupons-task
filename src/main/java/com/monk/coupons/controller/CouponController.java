package com.monk.coupons.controller;

import com.monk.coupons.model.dto.ApplicableCouponResponse;
import com.monk.coupons.model.dto.CartDto;
import com.monk.coupons.model.dto.CreateCouponRequest;
import com.monk.coupons.model.entity.Coupon;
import com.monk.coupons.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CouponController {
    private final CouponService couponService;

    @PostMapping("/coupons")
    public ResponseEntity<Coupon> create(@RequestBody CreateCouponRequest req) {
        return ResponseEntity.ok(couponService.createCoupon(req));
    }

    @GetMapping("/coupons")
    public ResponseEntity<List<Coupon>> all() {
        return ResponseEntity.ok(couponService.getAll());
    }

    @GetMapping("/coupons/{id}")
    public ResponseEntity<?> byId(@PathVariable Long id) {
        return couponService.getById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/coupons/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody CreateCouponRequest req) {
        return couponService.update(id, req)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/coupons/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        couponService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/applicable-coupons")
    public ResponseEntity<List<ApplicableCouponResponse>> applicable(@RequestBody CartDto cart) {
        return ResponseEntity.ok(couponService.applicableCoupons(cart));
    }

    @PostMapping("/apply-coupon/{id}")
    public ResponseEntity<?> apply(@PathVariable Long id, @RequestBody CartDto cart) {
        return couponService.applyCoupon(id, cart)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.status(400).body("Coupon not applicable or not found"));
    }
}
