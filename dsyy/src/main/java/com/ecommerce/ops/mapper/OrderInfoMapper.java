package com.ecommerce.ops.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.ops.entity.*;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

public interface OrderInfoMapper extends BaseMapper<OrderInfo> {
    @Select("SELECT DATE(created_at) AS date, COUNT(*) AS orderCount, SUM(pay_amount) AS totalAmount " +
            "FROM order_info WHERE created_at >= #{startDate} GROUP BY DATE(created_at) ORDER BY date")
    List<Map<String, Object>> selectDailyStats(@Param("startDate") String startDate);

    @Select("SELECT channel_source AS channel, COUNT(*) AS count, SUM(pay_amount) AS amount " +
            "FROM order_info WHERE created_at >= #{startDate} AND channel_source IS NOT NULL " +
            "GROUP BY channel_source")
    List<Map<String, Object>> selectChannelStats(@Param("startDate") String startDate);

    @Select("SELECT p.name, SUM(oi.quantity * oi.product_price) AS revenue " +
            "FROM order_item oi " +
            "JOIN order_info o ON oi.order_id = o.id " +
            "JOIN product p ON oi.product_id = p.id " +
            "WHERE DATE(o.created_at) = #{date} " +
            "GROUP BY p.id, p.name " +
            "ORDER BY revenue DESC LIMIT #{limit}")
    List<Map<String, Object>> selectTodayTopRevenueProducts(@Param("date") String date, @Param("limit") int limit);

    @Select("SELECT p.name, SUM(oi.quantity) AS salesCount " +
            "FROM order_item oi " +
            "JOIN order_info o ON oi.order_id = o.id " +
            "JOIN product p ON oi.product_id = p.id " +
            "WHERE DATE(o.created_at) = #{date} " +
            "GROUP BY p.id, p.name " +
            "ORDER BY salesCount DESC LIMIT #{limit}")
    List<Map<String, Object>> selectTodayTopOrderProducts(@Param("date") String date, @Param("limit") int limit);
}
