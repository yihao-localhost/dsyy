package com.ecommerce.ops.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("channel_post")
public class ChannelPost {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long channelId;
    private Long contentId;
    private String title;
    private String content;
    private String postUrl;
    private Integer viewsCount;
    private Integer likesCount;
    private Integer commentsCount;
    private Integer sharesCount;
    private Integer conversions;
    private String status;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime publishedAt;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createdAt;
}