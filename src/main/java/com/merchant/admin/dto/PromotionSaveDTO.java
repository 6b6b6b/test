package com.merchant.admin.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class PromotionSaveDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String type;
    private String ruleConfig;
    @NotNull
    private LocalDateTime startTime;
    @NotNull
    private LocalDateTime endTime;
    private Integer priority;
    private List<Long> productIds;
}
