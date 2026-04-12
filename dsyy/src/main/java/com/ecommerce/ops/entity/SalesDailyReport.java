package com.ecommerce.ops.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("sales_daily_report")
public class SalesDailyReport {
    @TableId(type = IdType.AUTO)
    private Long id;
    private LocalDate reportDate;
    private Integer totalOrders;
    private BigDecimal totalAmount;
    private BigDecimal totalCost;
    private BigDecimal totalProfit;
    private Integer newCustomers;
    private Integer returnCustomers;
    private BigDecimal avgOrderValue;
    private Long topProductId;
    private String channelStats;
    private LocalDateTime createdAt;
}