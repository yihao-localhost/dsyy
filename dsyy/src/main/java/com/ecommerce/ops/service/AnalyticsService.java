package com.ecommerce.ops.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ecommerce.ops.entity.SalesDailyReport;
import com.ecommerce.ops.mapper.SalesDailyReportMapper;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

@Service
public class AnalyticsService extends ServiceImpl<SalesDailyReportMapper, SalesDailyReport> {

    public List<SalesDailyReport> getReportRange(LocalDate start, LocalDate end) {
        return list(new LambdaQueryWrapper<SalesDailyReport>()
                .ge(SalesDailyReport::getReportDate, start)
                .le(SalesDailyReport::getReportDate, end)
                .orderByAsc(SalesDailyReport::getReportDate));
    }
}