package com.ecommerce.ops.service;

import com.ecommerce.ops.entity.MarketingContent;
import com.ecommerce.ops.entity.Product;
import com.ecommerce.ops.mapper.MarketingContentMapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiContentService extends ServiceImpl<MarketingContentMapper, MarketingContent> {

    @Value("${ai.api-url}")
    private String apiUrl;
    @Value("${ai.api-key}")
    private String apiKey;
    @Value("${ai.model}")
    private String model;

    private final ProductService productService;
    private final WebClient.Builder webClientBuilder;

    /**
     * 调用 AI 接口生成营销文案
     */
    public String generateContent(Long productId, String contentType, String keywords) {
        Product product = productId != null ? productService.getById(productId) : null;
        String userPrompt = buildUserPrompt(product, contentType, keywords);

        // ★ 修复1: 配置超时 —— R1推理模型可能需要较长时间
        HttpClient httpClient = HttpClient.create()
                .responseTimeout(Duration.ofSeconds(120));

        WebClient client = webClientBuilder
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .build();

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", "你是一位专业的电商运营文案专家，擅长撰写各类营销文案。请直接输出文案实际内容，不要输出思考过程、设计说明。"),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "max_tokens", 800,
                "temperature", 0.8
        );

        log.info("调用AI接口, model={}, prompt长度={}", model, userPrompt.length());

        Map<?, ?> response;
        try {
            response = client.post()
                    .uri(apiUrl)
                    .header("Authorization", "Bearer " + apiKey)
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(requestBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("AI接口调用失败", e);
            // ★ 修复2: 不生成兜底文案，直接抛异常让前端处理
            throw new RuntimeException("AI接口调用失败: " + e.getMessage());
        }

        log.info("AI接口原始响应: {}", response);

        if (response == null || !response.containsKey("choices")) {
            // 检查是否有错误信息
            String errorMsg = response != null ? response.toString() : "响应为空";
            log.error("AI接口返回异常: {}", errorMsg);
            throw new RuntimeException("AI接口返回数据异常: " + errorMsg);
        }

        List<Map<?, ?>> choices = (List<Map<?, ?>>) response.get("choices");
        if (choices == null || choices.isEmpty()) {
            throw new RuntimeException("AI接口返回choices为空");
        }

        Map<?, ?> message = (Map<?, ?>) choices.get(0).get("message");
        String content = (String) message.get("content");

        // ★ 修复3: R1推理模型的content可能为null，回答在reasoning_content中
        //    或者content中混有<think>标签，需要清理
        if (content == null || content.isBlank()) {
            // 尝试从 reasoning_content 获取（部分R1模型会这样返回）
            String reasoning = (String) message.get("reasoning_content");
            if (reasoning != null && !reasoning.isBlank()) {
                log.warn("content为空，reasoning_content有内容，可能需要更换为非推理模型");
            }
            throw new RuntimeException("AI未生成有效文案内容，请重试或更换模型");
        }

        // ★ 修复4: 清理R1模型可能混入的<think>标签
        content = cleanThinkingTags(content);

        if (content.isBlank()) {
            throw new RuntimeException("AI生成的文案清理后为空，请重试");
        }

        log.info("AI生成文案成功, 长度={}", content.length());
        return content;
    }

    /**
     * 清理R1模型返回内容中的<think>思考标签
     */
    private String cleanThinkingTags(String content) {
        if (content == null) return null;
        // 移除 <think>...</think> 及其内容
        return content.replaceAll("(?s)<think>.*?</think>", "").trim();
    }

    private String buildUserPrompt(Product product, String contentType, String keywords) {
        StringBuilder sb = new StringBuilder();
        sb.append("请根据以下信息生成营销文案：\n\n");

        if (product != null) {
            sb.append("【商品信息】\n");
            sb.append("商品名称：").append(product.getName()).append("\n");
            sb.append("价格：¥").append(product.getPrice()).append("\n");
            sb.append("描述：").append(product.getDescription()).append("\n");
            sb.append("标签：").append(product.getTags()).append("\n\n");
        }

        if (keywords != null && !keywords.isEmpty()) {
            sb.append("【关键卖点】").append(keywords).append("\n\n");
        }

        switch (contentType) {
            case "PRODUCT_DESC" -> sb.append("请生成一段吸引人的商品详情描述，突出产品卖点。只需要给我文案实际内容，不包含设计说明、tag等。");
            case "AD_COPY"      -> sb.append("请生成一段短视频/信息流广告文案。只需要给我文案实际内容，不包含设计说明、tag等。");
            case "SOCIAL_POST"  -> sb.append("请生成一条适合小红书/微信的种草文案，语气轻松真实，带上emoji。只需要给我文案实际内容，不包含设计说明、tag等。");
            case "EMAIL"        -> sb.append("请生成一封营销邮件，包含标题和正文，专业且有吸引力。只需要给我文案实际内容，不包含设计说明、tag等。");
            default             -> sb.append("请生成一段通用营销文案。只需要给我文案实际内容，不包含设计说明、tag等。");
        }

        return sb.toString();
    }

    public Page<MarketingContent> pageContents(int page, int size, String contentType, String notContentType, String status) {
        LambdaQueryWrapper<MarketingContent> wrapper = new LambdaQueryWrapper<>();

        // 如果传了具体类型，则精准匹配
        if (contentType != null && !contentType.isEmpty()) {
            wrapper.eq(MarketingContent::getContentType, contentType);
        }

        if (notContentType != null && !notContentType.isEmpty()) {
            wrapper.ne(MarketingContent::getContentType, notContentType);
        }

        if (status != null && !status.isEmpty()) {
            wrapper.eq(MarketingContent::getStatus, status);
        }

        wrapper.orderByDesc(MarketingContent::getCreatedAt);
        return page(new Page<>(page, size), wrapper);
    }
}