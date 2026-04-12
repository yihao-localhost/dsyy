package com.ecommerce.ops.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ecommerce.ops.entity.Product;
import com.ecommerce.ops.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService extends ServiceImpl<ProductMapper, Product> {

    public Page<Product> pageProducts(int page, int size, String keyword, Long categoryId, Integer status) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Product::getName, keyword).or().like(Product::getTags, keyword);
        }
        if (categoryId != null) wrapper.eq(Product::getCategoryId, categoryId);
        if (status != null) wrapper.eq(Product::getStatus, status);
        wrapper.orderByDesc(Product::getUpdatedAt);
        return page(new Page<>(page, size), wrapper);
    }

    public List<Map<String, Object>> getTopSales(int limit) {
        return baseMapper.selectTopSales(limit);
    }

    public boolean updateStock(Long productId, int delta) {
        Product p = getById(productId);
        if (p == null) return false;
        p.setStock(p.getStock() + delta);
        return updateById(p);
    }
}