package com.merchant.admin.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class ProductSaveDTO {
    private Long id;
    @NotBlank(message = "商品名称不能为空")
    private String name;
    private Long categoryId;
    private String description;
    private String coverImage;
    @NotNull(message = "售价不能为空")
    private BigDecimal sellingPrice;
    private BigDecimal originalPrice;
    private BigDecimal costPrice;
    @NotNull(message = "库存不能为空")
    private Integer stock;
    private String unit;
    private Integer sort;
    private List<SkuItem> skus;

    @Data
    public static class SkuItem {
        private Long id;
        private String specName;
        private String specValue;
        private BigDecimal price;
        private Integer stock;
    }
}
