package com.ecommerce.ops.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.entity.MarketingContent;
import com.ecommerce.ops.service.AiContentService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/marketing")
@RequiredArgsConstructor
public class MarketingContentController {

    private final AiContentService aiContentService;

    @GetMapping
    public Result<Page<MarketingContent>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String contentType,
            @RequestParam(required = false) String notContentType,
            @RequestParam(required = false) String status) {

        return Result.ok(aiContentService.pageContents(page, size, contentType, notContentType, status));
    }

    @PostMapping("/generate")
    public Result<String> generate(@RequestBody GenerateRequest req) {
        String content = aiContentService.generateContent(req.getProductId(), req.getContentType(), req.getKeywords());
        return Result.ok(content);
    }

    @PostMapping
    public Result<MarketingContent> save(@RequestBody MarketingContent content) {
        aiContentService.save(content);
        return Result.ok(content);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody MarketingContent content) {
        content.setId(id);
        aiContentService.updateById(content);
        return Result.ok();
    }

    @PutMapping("/{id}/publish")
    public Result<?> publish(@PathVariable Long id) {
        MarketingContent mc = aiContentService.getById(id);
        if (mc == null) return Result.fail("文案不存在");
        mc.setStatus("PUBLISHED");
        aiContentService.updateById(mc);
        return Result.ok();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        // 调用 Service 层直接根据 ID 删除
        boolean removed = aiContentService.removeById(id);
        if (!removed) {
            return Result.fail("删除失败，记录不存在");
        }
        return Result.ok();
    }

    @Data
    static class GenerateRequest {
        private Long productId;
        private String contentType;
        private String keywords;
    }
}