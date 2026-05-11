package com.merchant.admin.controller;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.common.Result;
import com.merchant.admin.dto.PromotionSaveDTO;
import com.merchant.admin.entity.Promotion;
import com.merchant.admin.service.PromotionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/promotions")
public class PromotionController {

    private final PromotionService promotionService;

    public PromotionController(PromotionService promotionService) {
        this.promotionService = promotionService;
    }

    @GetMapping
    public Result<PageResult<Promotion>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        return Result.success(promotionService.page(page, pageSize));
    }

    @GetMapping("/{id}")
    public Result<Promotion> detail(@PathVariable Long id) {
        return Result.success(promotionService.detail(id));
    }

    @PostMapping
    public Result<Promotion> create(@Valid @RequestBody PromotionSaveDTO dto) {
        return Result.success(promotionService.create(dto));
    }

    @PutMapping("/{id}")
    public Result<Promotion> update(@PathVariable Long id, @Valid @RequestBody PromotionSaveDTO dto) {
        dto.setId(id);
        return Result.success(promotionService.update(dto));
    }

    @PutMapping("/{id}/end")
    public Result<Void> end(@PathVariable Long id) {
        promotionService.end(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        promotionService.delete(id);
        return Result.success();
    }
}
