package com.merchant.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.merchant.admin.common.BizException;
import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PriceAdjustDTO;
import com.merchant.admin.dto.ProductQuery;
import com.merchant.admin.dto.ProductSaveDTO;
import com.merchant.admin.entity.Product;
import com.merchant.admin.entity.Sku;
import com.merchant.admin.enums.ProductStatus;
import com.merchant.admin.mapper.ProductMapper;
import com.merchant.admin.mapper.SkuMapper;
import com.merchant.admin.security.JwtFilter;
import com.merchant.admin.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final SkuMapper skuMapper;

    public ProductServiceImpl(ProductMapper productMapper, SkuMapper skuMapper) {
        this.productMapper = productMapper;
        this.skuMapper = skuMapper;
    }

    @Override
    public PageResult<Product> page(ProductQuery query) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .eq(query.getCategoryId() != null, Product::getCategoryId, query.getCategoryId())
                .eq(StringUtils.hasText(query.getStatus()), Product::getStatus, query.getStatus())
                .like(StringUtils.hasText(query.getKeyword()), Product::getName, query.getKeyword())
                .orderByDesc(Product::getSort)
                .orderByDesc(Product::getCreatedAt);

        Page<Product> page = productMapper.selectPage(
                new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    public Product detail(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BizException(404, "商品不存在");
        return p;
    }

    @Override
    @Transactional
    public Product create(ProductSaveDTO dto) {
        Product p = new Product();
        BeanUtils.copyProperties(dto, p);
        p.setMerchantId(JwtFilter.getMerchantId());
        p.setStatus(ProductStatus.ON_SHELF.name());
        productMapper.insert(p);

        if (dto.getSkus() != null) {
            for (var item : dto.getSkus()) {
                Sku sku = new Sku();
                sku.setProductId(p.getId());
                sku.setMerchantId(JwtFilter.getMerchantId());
                BeanUtils.copyProperties(item, sku);
                skuMapper.insert(sku);
            }
        }
        return p;
    }

    @Override
    @Transactional
    public Product update(ProductSaveDTO dto) {
        Product p = productMapper.selectById(dto.getId());
        if (p == null) throw new BizException(404, "商品不存在");
        BeanUtils.copyProperties(dto, p, "merchantId", "status", "createdAt");
        productMapper.updateById(p);

        skuMapper.delete(new LambdaQueryWrapper<Sku>().eq(Sku::getProductId, p.getId()));
        if (dto.getSkus() != null) {
            for (var item : dto.getSkus()) {
                Sku sku = new Sku();
                sku.setProductId(p.getId());
                sku.setMerchantId(JwtFilter.getMerchantId());
                BeanUtils.copyProperties(item, sku);
                skuMapper.insert(sku);
            }
        }
        return p;
    }

    @Override
    public void toggleStatus(Long id) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BizException(404, "商品不存在");
        p.setStatus(ProductStatus.ON_SHELF.name().equals(p.getStatus())
                ? ProductStatus.OFF_SHELF.name() : ProductStatus.ON_SHELF.name());
        productMapper.updateById(p);
    }

    @Override
    public void adjustPrice(Long id, PriceAdjustDTO dto) {
        Product p = productMapper.selectById(id);
        if (p == null) throw new BizException(404, "商品不存在");
        p.setSellingPrice(dto.getSellingPrice());
        productMapper.updateById(p);
    }

    @Override
    public void delete(Long id) {
        productMapper.deleteById(id);
        skuMapper.delete(new LambdaQueryWrapper<Sku>().eq(Sku::getProductId, id));
    }
}
