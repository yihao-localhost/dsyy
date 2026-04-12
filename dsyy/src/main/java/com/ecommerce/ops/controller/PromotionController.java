package com.ecommerce.ops.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.entity.Promotion;
import com.ecommerce.ops.service.PromotionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/promotions")
@RequiredArgsConstructor
public class PromotionController {

    private final PromotionService promotionService;

    @GetMapping
    public Result<Page<Promotion>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String type) {
        return Result.ok(promotionService.pagePromotions(page, size, status, type));
    }

    @GetMapping("/active")
    public Result<List<Promotion>> active() {
        return Result.ok(promotionService.getActivePromotions());
    }

    @GetMapping("/{id}")
    public Result<Promotion> detail(@PathVariable Long id) {
        return Result.ok(promotionService.getById(id));
    }

    @PostMapping
    public Result<Promotion> create(@RequestBody Promotion promotion) {
        promotionService.save(promotion);
        return Result.ok(promotion);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Promotion promotion) {
        promotion.setId(id);
        promotionService.updateById(promotion);
        return Result.ok();
    }

    @PutMapping("/{id}/status")
    public Result<?> updateStatus(@PathVariable Long id, @RequestParam String status) {
        Promotion p = promotionService.getById(id);
        if (p == null) return Result.fail("活动不存在");
        p.setStatus(status);
        promotionService.updateById(p);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        promotionService.removeById(id);
        return Result.ok();
    }
}