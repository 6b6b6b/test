package com.merchant.admin.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PackageSaveDTO {
    private Long id;
    @NotBlank
    private String name;
    @NotBlank
    private String type;
    private List<ComboItem> comboItems;
    private List<TierRule> tierRules;
    private BigDecimal comboPrice;

    @Data
    public static class ComboItem {
        private Long productId;
        private Integer qty;
    }

    @Data
    public static class TierRule {
        private Integer minQty;
        private BigDecimal discount;
    }
}
