package com.merchant.admin.controller;

import com.merchant.admin.common.Result;
import com.merchant.admin.entity.Sku;
import com.merchant.admin.mapper.SkuMapper;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skus")
public class SkuController {

    private final SkuMapper skuMapper;

    public SkuController(SkuMapper skuMapper) {
        this.skuMapper = skuMapper;
    }

    @PostMapping
    public Result<Sku> create(@RequestBody Sku sku) {
        skuMapper.insert(sku);
        return Result.success(sku);
    }

    @PutMapping("/{id}")
    public Result<Sku> update(@PathVariable Long id, @RequestBody Sku sku) {
        sku.setId(id);
        skuMapper.updateById(sku);
        return Result.success(sku);
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        skuMapper.deleteById(id);
        return Result.success();
    }
}
