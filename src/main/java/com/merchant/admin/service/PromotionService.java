package com.merchant.admin.service;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PromotionSaveDTO;
import com.merchant.admin.dto.CouponSaveDTO;
import com.merchant.admin.entity.Promotion;
import com.merchant.admin.entity.Coupon;

public interface PromotionService {
    PageResult<Promotion> page(Integer page, Integer pageSize);
    Promotion detail(Long id);
    Promotion create(PromotionSaveDTO dto);
    Promotion update(PromotionSaveDTO dto);
    void end(Long id);
    void delete(Long id);

    PageResult<Coupon> couponPage(Integer page, Integer pageSize);
    Coupon couponDetail(Long id);
    Coupon createCoupon(CouponSaveDTO dto);
    Coupon updateCoupon(CouponSaveDTO dto);
    void deleteCoupon(Long id);
}
