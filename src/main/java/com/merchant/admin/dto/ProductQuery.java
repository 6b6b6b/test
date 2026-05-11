package com.merchant.admin.dto;
import lombok.Data;

@Data
public class ProductQuery {
    private Integer page = 1;
    private Integer pageSize = 20;
    private String keyword;
    private Long categoryId;
    private String status;
}
