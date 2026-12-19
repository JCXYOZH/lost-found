package com.lzh.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.lzh.common.JsonUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class OpenAiCompatibleClient implements AiClient {
    private final String baseUrl;
    private final String apiKey;
    private final String model;
    private final int timeoutSeconds;
    private final int retryCount;
    private final boolean disableThinking;

    public OpenAiCompatibleClient(String baseUrl, String apiKey, String model, int timeoutSeconds, int retryCount) {
        this(baseUrl, apiKey, model, timeoutSeconds, retryCount, true);
    }

    public OpenAiCompatibleClient(String baseUrl, String apiKey, String model, int timeoutSeconds, int retryCount, boolean disableThinking) {
        this.baseUrl = trimSlash(baseUrl);
        this.apiKey = apiKey;
        this.model = model == null || model.trim().isEmpty() ? "local-model" : model.trim();
        this.timeoutSeconds = Math.max(1, timeoutSeconds);
        this.retryCount = Math.max(0, retryCount);
        this.disableThinking = disableThinking;
    }

    @Override
    public AiClientResponse chat(String scenario, String systemPrompt, String userPrompt) {
        if (baseUrl == null || baseUrl.isEmpty() || apiKey == null || apiKey.isEmpty()) {
            return AiClientResponse.failure("AI 服务未配置", 0L, model);
        }
        long started = System.currentTimeMillis();
        String lastError = "AI 服务调用失败";
        for (int attempt = 0; attempt <= retryCount; attempt++) {
            try {
                String content = sendOnce(systemPrompt, userPrompt);
                return AiClientResponse.success(content, System.currentTimeMillis() - started, model);
            } catch (Exception ex) {
                lastError = sanitizeError(ex.getMessage());
            }
        }
        return AiClientResponse.failure(lastError, System.currentTimeMillis() - started, model);
    }

    private String sendOnce(String systemPrompt, String userPrompt) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("temperature", 0.1);
        List<Map<String, String>> messages = new ArrayList<>();
        messages.add(message("system", systemPrompt));
        messages.add(message("user", userPrompt));
        body.put("messages", messages);
        if (disableThinking) {
            Map<String, Object> templateOptions = new LinkedHashMap<>();
            templateOptions.put("enable_thinking", false);
            body.put("chat_template_kwargs", templateOptions);
        }

        byte[] bytes = JsonUtil.mapper().writeValueAsBytes(body);
        HttpURLConnection connection = (HttpURLConnection) new URL(baseUrl + "/chat/completions").openConnection();
        connection.setRequestMethod("POST");
        connection.setConnectTimeout(timeoutSeconds * 1000);
        connection.setReadTimeout(timeoutSeconds * 1000);
        connection.setDoOutput(true);
        connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        connection.setRequestProperty("Authorization", "Bearer " + apiKey);
        try (OutputStream output = connection.getOutputStream()) {
            output.write(bytes);
        }
        int status = connection.getResponseCode();
        InputStream input = status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream();
        String response = readLimited(input, 1024 * 1024);
        connection.disconnect();
        if (status < 200 || status >= 300) {
            throw new IOException("AI HTTP " + status + ": " + abbreviate(response, 300));
        }
        JsonNode root = JsonUtil.readTree(response);
        JsonNode content = root.path("choices").path(0).path("message").path("content");
        if (content.isMissingNode() || content.asText().trim().isEmpty()) {
            throw new IOException("AI 返回缺少 message.content");
        }
        return content.asText();
    }

    private Map<String, String> message(String role, String content) {
        Map<String, String> item = new LinkedHashMap<>();
        item.put("role", role);
        item.put("content", content);
        return item;
    }

    private String readLimited(InputStream input, int limit) throws IOException {
        if (input == null) {
            return "";
        }
        try (InputStream stream = input; ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            byte[] buffer = new byte[4096];
            int total = 0;
            int read;
            while ((read = stream.read(buffer)) != -1) {
                int allowed = Math.min(read, limit - total);
                if (allowed > 0) {
                    output.write(buffer, 0, allowed);
                    total += allowed;
                }
                if (total >= limit) {
                    break;
                }
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private String sanitizeError(String message) {
        if (message == null) {
            return "AI 服务调用失败";
        }
        String cleaned = message.replace(apiKey == null ? "" : apiKey, "[REDACTED]").replaceAll("[\\r\\n]+", " ");
        return abbreviate(cleaned, 500);
    }

    private String abbreviate(String value, int max) {
        if (value == null) { return ""; }
        return value.length() <= max ? value : value.substring(0, max);
    }

    private String trimSlash(String value) {
        if (value == null) { return null; }
        String result = value.trim();
        while (result.endsWith("/")) { result = result.substring(0, result.length() - 1); }
        return result;
    }

    @Override
    public String getModelName() { return model; }
}
