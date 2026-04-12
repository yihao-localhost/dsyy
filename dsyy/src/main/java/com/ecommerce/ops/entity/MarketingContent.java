package com.ecommerce.ops.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("marketing_content")
public class MarketingContent {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long promotionId;
    private String title;
    private String content;
    private String contentType;
    private String keywords;
    private String aiModel;
    private String status;
    private String publishChannel;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}