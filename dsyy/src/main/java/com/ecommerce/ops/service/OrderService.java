package com.ecommerce.ops.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.ops.entity.OrderInfo;
import com.ecommerce.ops.entity.OrderItem;
import com.ecommerce.ops.entity.Product;
import com.ecommerce.ops.mapper.OrderInfoMapper;
import com.ecommerce.ops.mapper.OrderItemMapper;
import com.ecommerce.ops.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService extends ServiceImpl<OrderInfoMapper, OrderInfo> {

    private final OrderItemMapper orderItemMapper;
    private final ProductService productService;

    public Page<OrderInfo> pageOrders(int page, int size, String status, String keyword) {
        LambdaQueryWrapper<OrderInfo> wrapper = new LambdaQueryWrapper<>();
        if (status != null && !status.isEmpty()) wrapper.eq(OrderInfo::getStatus, status);
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(OrderInfo::getOrderNo, keyword)
                    .or().like(OrderInfo::getCustomerName, keyword));
        }
        wrapper.orderByDesc(OrderInfo::getCreatedAt);
        return page(new Page<>(page, size), wrapper);
    }

    @Transactional
    public OrderInfo createOrder(OrderInfo order, List<OrderItem> items) {
        String orderNo = "ORD" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        order.setOrderNo(orderNo);
        order.setStatus("PENDING");
        
        // 检查并扣减库存
        for (OrderItem item : items) {
            if (!checkAndReduceStock(item.getProductId(), item.getQuantity())) {
                throw new RuntimeException("商品库存不足: " + item.getProductName());
            }
        }
        
        save(order);
        for (OrderItem item : items) {
            item.setOrderId(order.getId());
            orderItemMapper.insert(item);
        }
        return order;
    }

    /**
     * 检查并扣减商品库存
     */
    private boolean checkAndReduceStock(Long productId, Integer quantity) {
        // 获取商品信息
        Product product = productService.getById(productId);
        if (product == null || product.getStock() < quantity) {
            return false;
        }
        
        // 扣减库存
        product.setStock(product.getStock() - quantity);
        product.setSalesCount(product.getSalesCount() + quantity);
        return productService.updateById(product);
    }

    @Transactional
    public boolean updateOrder(Long id, OrderInfo order, List<OrderItem> items) {
        // 获取原始订单信息
        OrderInfo originalOrder = getById(id);
        if (originalOrder == null) {
            return false;
        }

        // 获取原始订单项
        List<OrderItem> originalItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));

        // 恢复原始库存
        restoreStock(originalItems);

        // 检查并扣减新订单的库存
        for (OrderItem item : items) {
            if (!checkAndReduceStock(item.getProductId(), item.getQuantity())) {
                // 如果库存不足，恢复之前扣减的库存
                rollbackStock(items);
                throw new RuntimeException("商品库存不足: " + item.getProductName());
            }
        }

        // 更新订单基本信息
        order.setId(id);
        order.setOrderNo(originalOrder.getOrderNo()); // 保持原有订单号不变
        order.setCreatedAt(originalOrder.getCreatedAt()); // 保持原有创建时间
        updateById(order);

        // 删除原始订单项
        orderItemMapper.delete(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id));

        // 插入新的订单项
        for (OrderItem item : items) {
            item.setOrderId(id);
            orderItemMapper.insert(item);
        }

        return true;
    }

    /**
     * 恢复订单项的库存
     */
    private void restoreStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            Product product = productService.getById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                product.setSalesCount(Math.max(0, product.getSalesCount() - item.getQuantity()));
                productService.updateById(product);
            }
        }
    }

    /**
     * 回滚已扣减的库存
     */
    private void rollbackStock(List<OrderItem> items) {
        for (OrderItem item : items) {
            Product product = productService.getById(item.getProductId());
            if (product != null) {
                product.setStock(product.getStock() + item.getQuantity());
                product.setSalesCount(Math.max(0, product.getSalesCount() - item.getQuantity()));
                productService.updateById(product);
            }
        }
    }
    public boolean updateStatus(Long id, String status) {
        OrderInfo order = getById(id);
        if (order == null) return false;
        order.setStatus(status);
        if ("PAID".equals(status)) order.setPaidAt(LocalDateTime.now());
        if ("SHIPPED".equals(status)) order.setShippedAt(LocalDateTime.now());
        if ("COMPLETED".equals(status)) order.setCompletedAt(LocalDateTime.now());
        return updateById(order);
    }

    public List<OrderItem> getOrderItems(Long orderId) {
        return orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
    }

    public List<Map<String, Object>> getDailyStats(String startDate) {
        return baseMapper.selectDailyStats(startDate);
    }

    public List<Map<String, Object>> getChannelStats(String startDate) {
        return baseMapper.selectChannelStats(startDate);
    }

    // 今日统计
    public Map<String, Object> getTodayStats() {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        String yesterday = LocalDateTime.now().minusDays(1).format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        
        // 今日统计
        LambdaQueryWrapper<OrderInfo> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.apply("DATE(created_at) = {0}", today);
        long todayCount = count(todayWrapper);
        List<OrderInfo> todayOrders = list(todayWrapper);
        double todayTotalAmount = todayOrders.stream()
                .mapToDouble(o -> o.getPayAmount() != null ? o.getPayAmount().doubleValue() : 0).sum();
        
        // 昨日统计
        LambdaQueryWrapper<OrderInfo> yesterdayWrapper = new LambdaQueryWrapper<>();
        yesterdayWrapper.apply("DATE(created_at) = {0}", yesterday);
        long yesterdayCount = count(yesterdayWrapper);
        List<OrderInfo> yesterdayOrders = list(yesterdayWrapper);
        double yesterdayTotalAmount = yesterdayOrders.stream()
                .mapToDouble(o -> o.getPayAmount() != null ? o.getPayAmount().doubleValue() : 0).sum();
        
        // 计算增长率
        double amountGrowth = yesterdayTotalAmount != 0 ? 
            ((todayTotalAmount - yesterdayTotalAmount) / yesterdayTotalAmount) * 100 : 0;
        double countGrowth = yesterdayCount != 0 ? 
            ((todayCount - yesterdayCount) / (double) yesterdayCount) * 100 : 0;
            
        return Map.of(
            "orderCount", todayCount, 
            "totalAmount", todayTotalAmount, 
            "date", today,
            "orderGrowth", Math.round(countGrowth * 100.0) / 100.0,  // 保留两位小数
            "amountGrowth", Math.round(amountGrowth * 100.0) / 100.0, // 保留两位小数
            "yesterdayOrderCount", yesterdayCount,
            "yesterdayTotalAmount", yesterdayTotalAmount
        );
    }
    
    // 获取今日销售额最高的商品TOP3
    public List<Map<String, Object>> getTodayTopRevenueProducts(int limit) {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return baseMapper.selectTodayTopRevenueProducts(today, limit);
    }
    
    // 获取今日订单数最多的商品TOP3
    public List<Map<String, Object>> getTodayTopOrderProducts(int limit) {
        String today = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        return baseMapper.selectTodayTopOrderProducts(today, limit);
    }
}
