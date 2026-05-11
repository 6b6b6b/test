package com.merchant.admin.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class RevenueRecordDTO {
    @NotBlank
    private String orderNo;
    private Long productId;
    private String productName;
    @NotNull
    private Integer quantity;
    @NotNull
    private BigDecimal unitPrice;
    @NotNull
    private BigDecimal totalAmount;
    private BigDecimal cost;
    @NotNull
    private LocalDateTime recordTime;
}
