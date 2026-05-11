package com.merchant.admin.service;

import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.RevenueQuery;
import com.merchant.admin.dto.RevenueRecordDTO;
import com.merchant.admin.entity.DailyRevenue;
import com.merchant.admin.entity.RevenueRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface RevenueService {
    PageResult<RevenueRecord> page(RevenueQuery query);
    RevenueRecord create(RevenueRecordDTO dto);
    List<DailyRevenue> dailySummary(LocalDate startDate, LocalDate endDate);
    Map<String, Object> stats();
    RevenueRecord sync(RevenueRecordDTO dto);
}
