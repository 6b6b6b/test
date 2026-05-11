package com.merchant.admin.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@TableName("daily_revenue")
public class DailyRevenue {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long merchantId;
    private LocalDate recordDate;
    private BigDecimal totalAmount;
    private BigDecimal totalCost;
    private BigDecimal totalProfit;
    private Integer orderCount;
}
