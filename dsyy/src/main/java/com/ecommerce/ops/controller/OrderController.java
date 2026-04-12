package com.ecommerce.ops.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.entity.OrderInfo;
import com.ecommerce.ops.entity.OrderItem;
import com.ecommerce.ops.service.OrderService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping
    public Result<Page<OrderInfo>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword) {
        return Result.ok(orderService.pageOrders(page, size, status, keyword));
    }

    @GetMapping("/{id}")
    public Result<OrderInfo> detail(@PathVariable Long id) {
        return Result.ok(orderService.getById(id));
    }

    @GetMapping("/{id}/items")
    public Result<List<OrderItem>> items(@PathVariable Long id) {
        return Result.ok(orderService.getOrderItems(id));
    }

    @PostMapping
    public Result<OrderInfo> create(@RequestBody CreateOrderRequest req) {
        return Result.ok(orderService.createOrder(req.getOrder(), req.getItems()));
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return orderService.updateStatus(id, status) ? Result.ok() : Result.fail("状态更新失败");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody UpdateOrderRequest req) {
        return orderService.updateOrder(id, req.getOrder(), req.getItems()) ? Result.ok() : Result.fail("订单更新失败");
    }

    @GetMapping("/today-stats")
    public Result<Map<String, Object>> todayStats() {
        return Result.ok(orderService.getTodayStats());
    }

    @GetMapping("/daily-stats")
    public Result<List<Map<String, Object>>> dailyStats(@RequestParam String startDate) {
        return Result.ok(orderService.getDailyStats(startDate));
    }

    @GetMapping("/channel-stats")
    public Result<List<Map<String, Object>>> channelStats(@RequestParam String startDate) {
        return Result.ok(orderService.getChannelStats(startDate));
    }

    @Data
    static class CreateOrderRequest {
        private OrderInfo order;
        private List<OrderItem> items;
    }

    @Data
    static class UpdateOrderRequest {
        private OrderInfo order;
        private List<OrderItem> items;
    }
}
