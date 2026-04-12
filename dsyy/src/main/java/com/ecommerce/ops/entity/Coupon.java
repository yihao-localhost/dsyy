package com.ecommerce.ops.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("coupon")
public class Coupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long promotionId;
    private String code;
    private String discountType;
    private BigDecimal discountValue;
    private BigDecimal minPurchase;
    private Integer totalCount;
    private Integer usedCount;
    private Integer status;
    private LocalDateTime expireAt;
    private LocalDateTime createdAt;
}