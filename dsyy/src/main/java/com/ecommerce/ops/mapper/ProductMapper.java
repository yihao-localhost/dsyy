package com.ecommerce.ops.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ecommerce.ops.entity.*;
import org.apache.ibatis.annotations.*;
import java.util.List;
import java.util.Map;

public interface ProductMapper extends BaseMapper<Product> {
    @Select("SELECT p.id, p.name, p.sales_count AS salesCount FROM product p ORDER BY p.sales_count DESC LIMIT #{limit}")
    List<Map<String, Object>> selectTopSales(@Param("limit") int limit);
}
