package com.ecommerce.ops.controller;

import com.ecommerce.ops.common.Result;
import com.ecommerce.ops.entity.MarketingContent;
import com.ecommerce.ops.service.ImageGenService;
import com.ecommerce.ops.service.AiContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;

@Slf4j
@RestController
@RequestMapping("/api/marketing/image")
@RequiredArgsConstructor
@Tag(name = "宣传图片生成")
public class ImageGenController {

    private final ImageGenService imageGenService;
    private final AiContentService aiContentService;

    /**
     * AI 生成宣传图片
     * POST /api/marketing/image/generate
     */
    @PostMapping("/generate")
    @Operation(summary = "AI图生图/文生图（腾讯云混元异步版）")
    public Result<String> generate(@RequestBody GenerateImageRequest req) {
        log.info("生成图片请求: prompt={}, resolution={}, 有无参考图={}",
                req.getPrompt(), req.getResolution(), req.getBase64Image() != null);

        String imageUrl = imageGenService.generateImage(
                req.getPrompt(),
                req.getNegativePrompt(),
                req.getResolution(),
                req.getBase64Image() // 新增传入参考图
        );
        return Result.ok(imageUrl);
    }

    /**
     * 保存图片记录到营销内容库
     * POST /api/marketing/image/save
     */
    @PostMapping("/save")
    @Operation(summary = "保存生成的图片记录")
    public Result<Void> save(@RequestBody SaveImageRequest req) {
        MarketingContent mc = new MarketingContent();
        mc.setProductId(req.getProductId());
        mc.setContentType("PROMO_IMAGE");
        mc.setTitle(req.getTitle());
        // content 存储图片URL（便于复用现有表结构）
        mc.setContent(req.getImageUrl());
        mc.setKeywords(req.getPrompt());
        mc.setAiModel("hunyuan-lite");
        mc.setStatus("DRAFT");
        mc.setCreatedAt(LocalDateTime.now());
        mc.setUpdatedAt(LocalDateTime.now());
        aiContentService.save(mc);
        return Result.ok(null);
    }

    /**
     * 发布图片
     * PUT /api/marketing/image/{id}/publish
     */
    @PutMapping("/{id}/publish")
    @Operation(summary = "发布图片")
    public Result<Void> publish(@PathVariable Long id) {
        MarketingContent mc = new MarketingContent();
        mc.setId(id);
        mc.setStatus("PUBLISHED");
        mc.setUpdatedAt(LocalDateTime.now());
        aiContentService.updateById(mc);
        return Result.ok(null);
    }

    @GetMapping("/proxy-download")
    @Operation(summary = "代理下载图片（解决跨域）")
    public void proxyDownload(
            @RequestParam String url,
            HttpServletResponse response) throws Exception {

        if (!url.startsWith("http://localhost") && !url.startsWith("https://") &&
                (!url.contains(".cos.ap-") && !url.contains(".myqcloud.com"))) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "非法URL");
            return;
        }

        java.net.HttpURLConnection conn = (java.net.HttpURLConnection)
                new java.net.URL(url).openConnection();
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(30_000);
        conn.setRequestProperty("User-Agent", "Mozilla/5.0");

        int code = conn.getResponseCode();
        if (code != 200) {
            response.sendError(code, "上游图片获取失败");
            return;
        }

        response.setContentType("image/jpeg");
        response.setHeader("Content-Disposition", "attachment; filename=\"promo_image.jpg\"");
        response.setHeader("Cache-Control", "no-cache");

        try (java.io.InputStream in = conn.getInputStream();
             java.io.OutputStream out = response.getOutputStream()) {
            in.transferTo(out);
        } finally {
            conn.disconnect();
        }
    }

    // ==================== 请求 DTO ====================

    @Data
    public static class GenerateImageRequest {
        private String prompt;
        private String negativePrompt;
        private String resolution;
        private String base64Image;
    }

    @Data
    public static class SaveImageRequest {
        private Long productId;
        private String title;
        private String prompt;
        private String imageUrl;
    }
}