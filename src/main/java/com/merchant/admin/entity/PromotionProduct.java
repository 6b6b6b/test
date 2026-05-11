package com.merchant.admin.entity;
import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("promotion_product")
public class PromotionProduct {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long promotionId;
    private Long productId;
}
