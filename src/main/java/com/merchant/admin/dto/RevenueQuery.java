package com.merchant.admin.dto;
import lombok.Data;
import java.time.LocalDate;

@Data
public class RevenueQuery {
    private Integer page = 1;
    private Integer pageSize = 20;
    private LocalDate startDate;
    private LocalDate endDate;
    private String keyword;
}
