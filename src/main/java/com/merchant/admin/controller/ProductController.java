package com.merchant.admin.controller;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.common.Result;
import com.merchant.admin.dto.PriceAdjustDTO;
import com.merchant.admin.dto.ProductQuery;
import com.merchant.admin.dto.ProductSaveDTO;
import com.merchant.admin.entity.Product;
import com.merchant.admin.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public Result<PageResult<Product>> list(ProductQuery query) {
        return Result.success(productService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.success(productService.detail(id));
    }

    @PostMapping
    public Result<Product> create(@Valid @RequestBody ProductSaveDTO dto) {
        return Result.success(productService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<Product> update(@PathVariable Long id, @Valid @RequestBody ProductSaveDTO dto) {
        dto.setId(id);
        return Result.success(productService.update(dto));
    }

    @PatchMapping("/{id}/status")
    public Result<Void> toggleStatus(@PathVariable Long id) {
        productService.toggleStatus(id);
        return Result.success();
    }

    @PatchMapping("/{id}/price")
    public Result<Void> adjustPrice(@PathVariable Long id, @Valid @RequestBody PriceAdjustDTO dto) {
        productService.adjustPrice(id, dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.delete(id);
        return Result.success();
    }
}
