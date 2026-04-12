package com.ecommerce.ops.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.ops.entity.Promotion;
import com.ecommerce.ops.mapper.PromotionMapper;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PromotionService extends ServiceImpl<PromotionMapper, Promotion> {

    public Page<Promotion> pagePromotions(int page, int size, String status, String type) {
        LambdaQueryWrapper<Promotion> wrapper = new LambdaQueryWrapper<>();
        if (status != null) wrapper.eq(Promotion::getStatus, status);
        if (type != null) wrapper.eq(Promotion::getType, type);
        wrapper.orderByDesc(Promotion::getCreatedAt);
        return page(new Page<>(page, size), wrapper);
    }

    public List<Promotion> getActivePromotions() {
        return list(new LambdaQueryWrapper<Promotion>()
                .eq(Promotion::getStatus, "ACTIVE")
                .le(Promotion::getStartTime, LocalDateTime.now())
                .ge(Promotion::getEndTime, LocalDateTime.now()));
    }

    // 定时任务：自动更新活动状态
    @Scheduled(fixedRate = 60000)
    public void autoUpdateStatus() {
        LocalDateTime now = LocalDateTime.now();
        // 到期的活动 → ENDED
        List<Promotion> expired = list(new LambdaQueryWrapper<Promotion>()
                .eq(Promotion::getStatus, "ACTIVE").lt(Promotion::getEndTime, now));
        expired.forEach(p -> { p.setStatus("ENDED"); updateById(p); });
        // 到达开始时间的草稿 → ACTIVE (如果需要自动激活)
    }
}