package com.ecommerce.ops.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class ImageGenService {

    @Value("${tencent.secret-id}")
    private String secretId;

    @Value("${tencent.secret-key}")
    private String secretKey;

    @Value("${tencent.image-gen.region:ap-guangzhou}")
    private String region;

    @Value("${tencent.image-gen.host}")
    private String HOST;

    @Value("${tencent.image-gen.service}")
    private String SERVICE;

    @Value("${tencent.image-gen.version}")
    private String VERSION;

    @Value("${app.image.save-dir:./img/}")
    private String saveDir;

    @Value("${app.image.base-url}")
    private String imageBaseUrl;

    // ✨ 固定的异步接口 Action
    private static final String ACTION_SUBMIT = "SubmitTextToImageJob";
    private static final String ACTION_QUERY = "QueryTextToImageJob";


    /**
     * 根据文本和参考图生成图片
     */
    public String generateImage(String prompt, String negativePrompt, String resolution, String base64Image) {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("提示词不能为空");
        }

        try {
            // 1. 提交生图任务
            String jobId = submitJob(prompt, resolution, base64Image);
            log.info("已提交生图任务, JobId={}", jobId);

            // 2. 轮询查询任务结果 (最多等 60 秒)
            String tencentImageUrl = pollJobResult(jobId, 30, 2000);
            log.info("生图成功，腾讯云临时URL={}", tencentImageUrl);

            // 3. 下载图片并保存到本地硬盘
            return downloadAndSaveToLocalDisk(tencentImageUrl);

        } catch (Exception e) {
            log.error("腾讯云生图失败", e);
            throw new RuntimeException("图片生成失败: " + e.getMessage(), e);
        }
    }

    /**
     * 步骤 1: 提交任务
     */
    private String submitJob(String prompt, String resolution, String base64Image) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("Prompt", prompt);
        body.put("Resolution", resolution != null && !resolution.isBlank() ? resolution : "1024:1024");
        body.put("LogoAdd", 0); // 去除水印

        // 如果有参考图，加入 Images 参数 (转为图生图)
        if (base64Image != null && !base64Image.isBlank()) {
            // 必须去掉前端传过来的 "data:image/jpeg;base64," 前缀
            String cleanBase64 = base64Image.contains(",") ? base64Image.split(",")[1] : base64Image;
            body.put("Images", Collections.singletonList(cleanBase64));
        }

        String bodyJson = toJson(body);
        String responseJson = callTencentApi(bodyJson, ACTION_SUBMIT);

        if (responseJson.contains("\"Error\"")) {
            throw new RuntimeException("提交接口报错: " + extractJsonField(responseJson, "Message"));
        }

        return extractJsonField(responseJson, "JobId");
    }

    /**
     * 步骤 2: 轮询查询结果
     */
// 步骤 2: 轮询查询结果
    private String pollJobResult(String jobId, int maxRetries, long sleepMillis) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("JobId", jobId);
        String bodyJson = toJson(body);

        for (int i = 0; i < maxRetries; i++) {
            Thread.sleep(sleepMillis); // 等待2秒再去查
            String responseJson = callTencentApi(bodyJson, ACTION_QUERY);

            String statusCode = extractJsonField(responseJson, "JobStatusCode");

            if ("5".equals(statusCode)) {
                int urlStart = responseJson.indexOf("\"ResultImage\":[\"") + 16;
                int urlEnd = responseJson.indexOf("\"", urlStart);
                String rawUrl = responseJson.substring(urlStart, urlEnd);

                return rawUrl.replace("\\u0026", "&");

            } else if ("4".equals(statusCode)) {
                // 处理失败
                String errorMsg = extractJsonField(responseJson, "JobErrorMsg");
                throw new RuntimeException("云端生成失败: " + errorMsg);
            }
            // 1 或 2 继续循环排队等待
            log.info("任务排队中... 第 {} 次查询", i + 1);
        }
        throw new RuntimeException("图片生成超时 (超过 " + (maxRetries * sleepMillis / 1000) + " 秒)");
    }

    /**
     * 步骤 3: 从腾讯云 URL 下载图片保存到本地
     */
    private String downloadAndSaveToLocalDisk(String imageUrl) {
        try {
            URL url = new URL(imageUrl);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(10000);
            conn.setReadTimeout(30000);

            try (InputStream in = conn.getInputStream();
                 ByteArrayOutputStream out = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
                byte[] imageBytes = out.toByteArray();

                File dir = new File(saveDir);
                if (!dir.exists()) dir.mkdirs();

                String fileName = UUID.randomUUID() + ".jpg";
                Path filePath = Paths.get(dir.getAbsolutePath(), fileName);
                Files.write(filePath, imageBytes);

                log.info("图片已成功下载并保存到本地: {}", filePath.toAbsolutePath());
                return imageBaseUrl + "/images/" + fileName;
            }
        } catch (Exception e) {
            log.error("下载临时图片失败", e);
            throw new RuntimeException("图片下载本地失败", e);
        }
    }

    // ===================== 腾讯云 API v3 签名 (需要传入 action) =====================

    private String callTencentApi(String bodyJson, String action) throws Exception {
        long timestamp = System.currentTimeMillis() / 1000;
        String date = new SimpleDateFormat("yyyy-MM-dd").format(new Date(timestamp * 1000));

        String canonicalHeaders = "content-type:application/json; charset=utf-8\nhost:" + HOST + "\n";
        String signedHeaders = "content-type;host";
        String hashedRequestPayload = sha256Hex(bodyJson);
        String canonicalRequest = "POST\n/\n\n" + canonicalHeaders + "\n" + signedHeaders + "\n" + hashedRequestPayload;

        String algorithm = "TC3-HMAC-SHA256";
        String credentialScope = date + "/" + SERVICE + "/tc3_request";
        String hashedCanonicalRequest = sha256Hex(canonicalRequest);
        String stringToSign = algorithm + "\n" + timestamp + "\n" + credentialScope + "\n" + hashedCanonicalRequest;

        byte[] secretDate = hmacSha256(("TC3" + secretKey).getBytes(StandardCharsets.UTF_8), date);
        byte[] secretService = hmacSha256(secretDate, SERVICE);
        byte[] secretSigning = hmacSha256(secretService, "tc3_request");
        String signature = bytesToHex(hmacSha256(secretSigning, stringToSign));

        String authorization = algorithm + " Credential=" + secretId + "/" + credentialScope + ", SignedHeaders=" + signedHeaders + ", Signature=" + signature;

        java.net.URL url = new java.net.URL("https://" + HOST);
        java.net.HttpURLConnection conn = (java.net.HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setConnectTimeout(10_000);
        conn.setReadTimeout(60_000);
        conn.setDoOutput(true);
        conn.setRequestProperty("Authorization", authorization);
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        conn.setRequestProperty("Host", HOST);
        // ✨ 这里动态传入 Action
        conn.setRequestProperty("X-TC-Action", action);
        conn.setRequestProperty("X-TC-Timestamp", String.valueOf(timestamp));
        conn.setRequestProperty("X-TC-Version", VERSION);
        conn.setRequestProperty("X-TC-Region", region);

        byte[] input = bodyJson.getBytes(StandardCharsets.UTF_8);
        conn.getOutputStream().write(input);

        int code = conn.getResponseCode();
        java.io.InputStream is = code < 400 ? conn.getInputStream() : conn.getErrorStream();
        String resp = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        conn.disconnect();
        return resp;
    }

    // JSON 解析和签名工具方法保持不变
    private String extractJsonField(String json, String field) {
        String key = "\"" + field + "\":\"";
        int start = json.indexOf(key);
        if (start < 0) {
            // 尝试匹配数字类型的状态码 (没有双引号)
            key = "\"" + field + "\":";
            start = json.indexOf(key);
            if (start < 0) return null;
            start += key.length();
            int end = json.indexOf(",", start);
            if (end < 0) end = json.indexOf("}", start);
            return json.substring(start, end).trim();
        }
        start += key.length();
        int end = json.indexOf("\"", start);
        return end < 0 ? null : json.substring(start, end);
    }

    private static String sha256Hex(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        return bytesToHex(md.digest(s.getBytes(StandardCharsets.UTF_8)));
    }

    private static byte[] hmacSha256(byte[] key, String msg) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(key, "HmacSHA256"));
        return mac.doFinal(msg.getBytes(StandardCharsets.UTF_8));
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    private static String toJson(Map<String, Object> map) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Object> e : map.entrySet()) {
            if (!first) sb.append(",");
            first = false;
            sb.append("\"").append(e.getKey()).append("\":");
            Object v = e.getValue();
            if (v instanceof String) {
                sb.append("\"").append(((String) v).replace("\"", "\\\"")).append("\"");
            } else if (v instanceof List) {
                sb.append("[");
                List<?> list = (List<?>) v;
                for (int i = 0; i < list.size(); i++) {
                    if (i > 0) sb.append(",");
                    sb.append("\"").append(list.get(i).toString().replace("\"", "\\\"")).append("\"");
                }
                sb.append("]");
            } else {
                sb.append(v);
            }
        }
        sb.append("}");
        return sb.toString();
    }
}