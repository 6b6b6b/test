package com.merchant.admin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.merchant.admin.common.BizException;
import com.merchant.admin.common.PageResult;
import com.merchant.admin.dto.RevenueQuery;
import com.merchant.admin.dto.RevenueRecordDTO;
import com.merchant.admin.entity.DailyRevenue;
import com.merchant.admin.entity.RevenueRecord;
import com.merchant.admin.mapper.DailyRevenueMapper;
import com.merchant.admin.mapper.RevenueRecordMapper;
import com.merchant.admin.security.JwtFilter;
import com.merchant.admin.service.RevenueService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RevenueServiceImpl implements RevenueService {

    private final RevenueRecordMapper revenueRecordMapper;
    private final DailyRevenueMapper dailyRevenueMapper;

    public RevenueServiceImpl(RevenueRecordMapper revenueRecordMapper, DailyRevenueMapper dailyRevenueMapper) {
        this.revenueRecordMapper = revenueRecordMapper;
        this.dailyRevenueMapper = dailyRevenueMapper;
    }

    @Override
    public PageResult<RevenueRecord> page(RevenueQuery query) {
        LambdaQueryWrapper<RevenueRecord> wrapper = new LambdaQueryWrapper<RevenueRecord>()
                .ge(query.getStartDate() != null, RevenueRecord::getRecordTime, query.getStartDate())
                .le(query.getEndDate() != null, RevenueRecord::getRecordTime,
                        query.getEndDate() != null ? query.getEndDate().plusDays(1) : null)
                .orderByDesc(RevenueRecord::getRecordTime);
        Page<RevenueRecord> page = revenueRecordMapper.selectPage(
                new Page<>(query.getPage(), query.getPageSize()), wrapper);
        return PageResult.of(page.getRecords(), page.getTotal(), page.getCurrent(), page.getSize());
    }

    @Override
    @Transactional
    public RevenueRecord create(RevenueRecordDTO dto) {
        RevenueRecord r = new RevenueRecord();
        BeanUtils.copyProperties(dto, r);
        r.setMerchantId(JwtFilter.getMerchantId());
        r.setSource("MANUAL");
        BigDecimal cost = r.getCost() != null ? r.getCost() : BigDecimal.ZERO;
        r.setProfit(r.getTotalAmount().subtract(cost));
        revenueRecordMapper.insert(r);
        updateDailyRevenue(r);
        return r;
    }

    @Override
    public List<DailyRevenue> dailySummary(LocalDate startDate, LocalDate endDate) {
        return dailyRevenueMapper.selectList(new LambdaQueryWrapper<DailyRevenue>()
                .ge(DailyRevenue::getRecordDate, startDate)
                .le(DailyRevenue::getRecordDate, endDate)
                .orderByAsc(DailyRevenue::getRecordDate));
    }

    @Override
    public Map<String, Object> stats() {
        Long merchantId = JwtFilter.getMerchantId();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        LocalDate monthStart = today.withDayOfMonth(1);

        Map<String, Object> result = new HashMap<>();

        // Today
        List<DailyRevenue> todayData = dailyRevenueMapper.selectList(new LambdaQueryWrapper<DailyRevenue>()
                .eq(DailyRevenue::getRecordDate, today));
        if (!todayData.isEmpty()) {
            DailyRevenue d = todayData.get(0);
            result.put("todayAmount", d.getTotalAmount());
            result.put("todayOrders", d.getOrderCount());
        } else {
            result.put("todayAmount", BigDecimal.ZERO);
            result.put("todayOrders", 0);
        }

        // Week
        List<DailyRevenue> weekData = dailyRevenueMapper.selectList(new LambdaQueryWrapper<DailyRevenue>()
                .ge(DailyRevenue::getRecordDate, weekStart)
                .le(DailyRevenue::getRecordDate, today));
        BigDecimal weekAmount = weekData.stream()
                .map(DailyRevenue::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("weekAmount", weekAmount);

        // Month
        List<DailyRevenue> monthData = dailyRevenueMapper.selectList(new LambdaQueryWrapper<DailyRevenue>()
                .ge(DailyRevenue::getRecordDate, monthStart)
                .le(DailyRevenue::getRecordDate, today));
        BigDecimal monthProfit = monthData.stream()
                .map(DailyRevenue::getTotalProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.put("monthProfit", monthProfit);

        return result;
    }

    @Override
    @Transactional
    public RevenueRecord sync(RevenueRecordDTO dto) {
        RevenueRecord r = new RevenueRecord();
        BeanUtils.copyProperties(dto, r);
        r.setSource("SYNC");
        BigDecimal cost = r.getCost() != null ? r.getCost() : BigDecimal.ZERO;
        r.setProfit(r.getTotalAmount().subtract(cost));
        revenueRecordMapper.insert(r);
        updateDailyRevenue(r);
        return r;
    }

    private void updateDailyRevenue(RevenueRecord r) {
        LocalDate date = r.getRecordTime().toLocalDate();
        List<DailyRevenue> existing = dailyRevenueMapper.selectList(
                new LambdaQueryWrapper<DailyRevenue>()
                        .eq(DailyRevenue::getRecordDate, date));
        if (existing.isEmpty()) {
            DailyRevenue dr = new DailyRevenue();
            dr.setMerchantId(r.getMerchantId());
            dr.setRecordDate(date);
            dr.setTotalAmount(r.getTotalAmount());
            dr.setTotalCost(r.getCost() != null ? r.getCost() : BigDecimal.ZERO);
            dr.setTotalProfit(r.getProfit());
            dr.setOrderCount(1);
            dailyRevenueMapper.insert(dr);
        } else {
            DailyRevenue dr = existing.get(0);
            dr.setTotalAmount(dr.getTotalAmount().add(r.getTotalAmount()));
            BigDecimal cost = r.getCost() != null ? r.getCost() : BigDecimal.ZERO;
            dr.setTotalCost(dr.getTotalCost().add(cost));
            dr.setTotalProfit(dr.getTotalProfit().add(r.getProfit()));
            dr.setOrderCount(dr.getOrderCount() + 1);
            dailyRevenueMapper.updateById(dr);
        }
    }
}
