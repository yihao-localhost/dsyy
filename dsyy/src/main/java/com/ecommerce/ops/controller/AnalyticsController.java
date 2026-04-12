package com.ecommerce.ops.controller;

import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.entity.SalesDailyReport;
import com.ecommerce.ops.service.AnalyticsService;
import com.ecommerce.ops.service.OrderService;
import com.ecommerce.ops.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final OrderService orderService;
    private final ProductService productService;

    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        Map<String, Object> result = new HashMap<>();
        result.put("todayStats", orderService.getTodayStats());
        result.put("topProducts", productService.getTopSales(5));
        result.put("todayTopRevenueProducts", orderService.getTodayTopRevenueProducts(3)); // 今日销售额TOP3
        result.put("todayTopOrderProducts", orderService.getTodayTopOrderProducts(3)); // 今日订单数TOP3

        // 近7天销售趋势
        String startDate = LocalDate.now().minusDays(6).toString();
        result.put("dailyTrend", orderService.getDailyStats(startDate));
        result.put("channelStats", orderService.getChannelStats(startDate));

        return Result.ok(result);
    }

    @GetMapping("/sales-report")
    public Result<List<SalesDailyReport>> salesReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return Result.ok(analyticsService.getReportRange(startDate, endDate));
    }
}
