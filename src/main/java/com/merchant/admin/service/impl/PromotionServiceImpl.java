package com.merchant.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.merchant.admin.common.BizException;
import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.CouponSaveDTO;
import com.merchant.admin.dto.PromotionSaveDTO;
import com.merchant.admin.entity.Coupon;
import com.merchant.admin.entity.Promotion;
import com.merchant.admin.entity.PromotionProduct;
import com.merchant.admin.mapper.CouponMapper;
import com.merchant.admin.mapper.PromotionMapper;
import com.merchant.admin.mapper.PromotionProductMapper;
import com.merchant.admin.security.JwtFilter;
import com.merchant.admin.service.PromotionService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class PromotionServiceImpl implements PromotionService {

    private final PromotionMapper promotionMapper;
    private final PromotionProductMapper promotionProductMapper;
    private final CouponMapper couponMapper;

    public PromotionServiceImpl(PromotionMapper promotionMapper,
                                PromotionProductMapper promotionProductMapper,
                                CouponMapper couponMapper) {
        this.promotionMapper = promotionMapper;
        this.promotionProductMapper = promotionProductMapper;
        this.couponMapper = couponMapper;
    }

    @Override
    public PageResult<Promotion> page(Integer pageNum, Integer pageSize) {
        Page<Promotion> page = promotionMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Promotion>().orderByDesc(Promotion::getCreatedAt));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Promotion detail(Long id) {
        Promotion p = promotionMapper.selectById(id);
        if (p == null) throw new BizException(404, "活动不存在");
        return p;
    }

    @Override
    @Transactional
    public Promotion create(PromotionSaveDTO dto) {
        Promotion p = new Promotion();
        BeanUtils.copyProperties(dto, p);
        p.setMerchantId(JwtFilter.getMerchantId());
        p.setStatus(determineStatus(p.getStartTime(), p.getEndTime()));
        promotionMapper.insert(p);
        if (dto.getProductIds() != null) {
            for (Long productId : dto.getProductIds()) {
                PromotionProduct pp = new PromotionProduct();
                pp.setPromotionId(p.getId());
                pp.setProductId(productId);
                promotionProductMapper.insert(pp);
            }
        }
        return p;
    }

    @Override
    @Transactional
    public Promotion update(PromotionSaveDTO dto) {
        Promotion p = promotionMapper.selectById(dto.getId());
        if (p == null) throw new BizException(404, "活动不存在");
        BeanUtils.copyProperties(dto, p, "merchantId", "createdAt");
        p.setStatus(determineStatus(p.getStartTime(), p.getEndTime()));
        promotionMapper.updateById(p);

        promotionProductMapper.delete(new LambdaQueryWrapper<PromotionProduct>()
                .eq(PromotionProduct::getPromotionId, p.getId()));
        if (dto.getProductIds() != null) {
            for (Long productId : dto.getProductIds()) {
                PromotionProduct pp = new PromotionProduct();
                pp.setPromotionId(p.getId());
                pp.setProductId(productId);
                promotionProductMapper.insert(pp);
            }
        }
        return p;
    }

    @Override
    public void end(Long id) {
        Promotion p = promotionMapper.selectById(id);
        if (p == null) throw new BizException(404, "活动不存在");
        p.setEndTime(LocalDateTime.now());
        p.setStatus("ENDED");
        promotionMapper.updateById(p);
    }

    @Override
    public void delete(Long id) {
        Promotion p = promotionMapper.selectById(id);
        if (p == null) throw new BizException(404, "活动不存在");
        if ("IN_PROGRESS".equals(p.getStatus())) throw new BizException("进行中的活动不能删除");
        promotionProductMapper.delete(new LambdaQueryWrapper<PromotionProduct>()
                .eq(PromotionProduct::getPromotionId, id));
        promotionMapper.deleteById(id);
    }

    @Override
    public PageResult<Coupon> couponPage(Integer pageNum, Integer pageSize) {
        Page<Coupon> page = couponMapper.selectPage(
                new Page<>(pageNum, pageSize),
                new LambdaQueryWrapper<Coupon>().orderByDesc(Coupon::getCreatedAt));
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Coupon couponDetail(Long id) {
        Coupon c = couponMapper.selectById(id);
        if (c == null) throw new BizException(404, "优惠券不存在");
        return c;
    }

    @Override
    public Coupon createCoupon(CouponSaveDTO dto) {
        Coupon c = new Coupon();
        BeanUtils.copyProperties(dto, c);
        c.setMerchantId(JwtFilter.getMerchantId());
        couponMapper.insert(c);
        return c;
    }

    @Override
    public Coupon updateCoupon(CouponSaveDTO dto) {
        Coupon c = couponMapper.selectById(dto.getId());
        if (c == null) throw new BizException(404, "优惠券不存在");

        BeanUtils.copyProperties(dto, c, "merchantId", "receivedCount", "usedCount", "createdAt");
        couponMapper.updateById(c);
        return c;

    }

    @Override
    public void deleteCoupon(Long id) {
        couponMapper.deleteById(id);
    }

    private String determineStatus(LocalDateTime start, LocalDateTime end) {
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(start)) return "NOT_STARTED";
        if (now.isAfter(end)) return "ENDED";
        return "IN_PROGRESS";
    }
}
