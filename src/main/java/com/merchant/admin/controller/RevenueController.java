package com.merchant.admin.controller;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.common.Result;
import com.merchant.admin.common.BizException;
import com.merchant.admin.dto.RevenueQuery;
import com.merchant.admin.dto.RevenueRecordDTO;
import com.merchant.admin.entity.DailyRevenue;
import com.merchant.admin.entity.RevenueRecord;
import com.merchant.admin.service.RevenueService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/revenue")
public class RevenueController {

    private final RevenueService revenueService;

    @Value("${sync.api-key:merchant-sync-key-2026}")
    private String apiKey;

    public RevenueController(RevenueService revenueService) {
        this.revenueService = revenueService;
    }

    @GetMapping("/records")
    public Result<PageResult<RevenueRecord>> records(RevenueQuery query) {
        return Result.success(revenueService.page(query));
    }

    @PostMapping("/records")
    public Result<RevenueRecord> create(@Valid @RequestBody RevenueRecordDTO dto) {
        return Result.success(revenueService.create(dto));
    }

    @GetMapping("/daily-summary")
    public Result<List<DailyRevenue>> dailySummary(
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        return Result.success(revenueService.dailySummary(startDate, endDate));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.success(revenueService.stats());
    }

    @PostMapping("/sync")
    public Result<RevenueRecord> sync(@RequestHeader("X-Api-Key") String key,
                                       @Valid @RequestBody RevenueRecordDTO dto) {
        if (!apiKey.equals(key)) {
            throw new BizException(403, "无效的API Key");
        }
        return Result.success(revenueService.sync(dto));
    }
}
