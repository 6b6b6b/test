package com.merchant.admin.service;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.PriceAdjustDTO;
import com.merchant.admin.dto.ProductQuery;
import com.merchant.admin.dto.ProductSaveDTO;
import com.merchant.admin.entity.Product;

public interface ProductService {
    PageResult<Product> page(ProductQuery query);
    Product detail(Long id);
    Product create(ProductSaveDTO dto);
    Product update(ProductSaveDTO dto);
    void toggleStatus(Long id);
    void adjustPrice(Long id, PriceAdjustDTO dto);
    void delete(Long id);
}
