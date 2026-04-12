package com.ecommerce.ops.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("media_channel")
public class MediaChannel {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String platform;
    private String accountName;
    private String accountId;
    private Integer followersCount;
    private String apiConfig;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}