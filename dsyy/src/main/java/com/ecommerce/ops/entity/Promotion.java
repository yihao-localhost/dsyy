package com.ecommerce.ops.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("promotion")
public class Promotion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String type;
    private String description;
    private String rules;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String targetProducts;
    private BigDecimal budget;
    private BigDecimal usedBudget;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}