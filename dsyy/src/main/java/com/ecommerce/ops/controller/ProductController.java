package com.ecommerce.ops.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.entity.Product;
import com.ecommerce.ops.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public Result<Page<Product>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.ok(productService.pageProducts(page, size, keyword, categoryId, status));
    }

    @GetMapping("/{id}")
    public Result<Product> detail(@PathVariable Long id) {
        return Result.ok(productService.getById(id));
    }

    @PostMapping
    public Result<Product> create(@RequestBody Product product) {
        productService.save(product);
        return Result.ok(product);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Product product) {
        product.setId(id);
        productService.updateById(product);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        productService.removeById(id);
        return Result.ok();
    }

    @PutMapping("/{id}/stock")
    public Result<?> updateStock(@PathVariable Long id, @RequestParam int delta) {
        return productService.updateStock(id, delta) ? Result.ok() : Result.fail("库存更新失败");
    }

    @GetMapping("/top-sales")
    public Result<List<Map<String, Object>>> topSales(@RequestParam(defaultValue = "5") int limit) {
        return Result.ok(productService.getTopSales(limit));
    }
}