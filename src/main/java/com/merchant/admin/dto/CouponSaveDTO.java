package com.merchant.admin.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CouponSaveDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String type;
    private String ruleConfig;
    @NotNull
    private Integer totalCount;
    @NotNull
    private LocalDateTime startTime;
    @NotNull
    private LocalDateTime endTime;
}
