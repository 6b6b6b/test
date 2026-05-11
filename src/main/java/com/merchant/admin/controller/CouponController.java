package com.merchant.admin.controller;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.common.Result;
import com.merchant.admin.dto.CouponSaveDTO;
import com.merchant.admin.entity.Coupon;
import com.merchant.admin.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/coupons")
public class CouponController {

    private final PromotionService promotionService;

    public CouponController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    public Result<PageResult<Coupon>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(promotionService.couponPage(page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Coupon> detail(@PathVariable Long id) {
        return Result.success(promotionService.couponDetail(id));
    }

    @PostMapping
    public Result<Coupon> create(@Valid @RequestBody CouponSaveDTO dto) {
        return Result.success(promotionService.createCoupon(dto));
    }

    @PutMapping("/{id}")
    public Result<Coupon> update(@PathVariable Long id, @Valid @RequestBody CouponSaveDTO dto) {
        dto.setId(id);
        return Result.success(promotionService.updateCoupon(dto));
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        promotionService.deleteCoupon(id);
        return Result.success();
    }
}
