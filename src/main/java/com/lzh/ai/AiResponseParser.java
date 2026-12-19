package com.lzh.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.lzh.common.JsonUtil;
import com.lzh.vo.AiResultVO;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class AiResponseParser {
    public AiResultVO parse(String raw, String scenario, String modelName) {
        try {
            String json = extractJson(raw);
            JsonNode root = JsonUtil.readTree(json);
            AiResultVO result = new AiResultVO();
            result.setScenario(scenario);
            result.setModelName(modelName);
            result.setRawJson(json);
            JsonNode categories = root.path("categorySuggestions");
            if (categories.isArray() && categories.size() > 0) {
                JsonNode first = categories.get(0);
                if (first.isObject()) {
                    result.setCategorySuggestion(first.path("categoryName").asText(first.path("name").asText(null)));
                    if (first.has("categoryId") && first.get("categoryId").canConvertToLong()) {
                        result.setCategoryId(first.get("categoryId").asLong());
                    }
                } else {
                    result.setCategorySuggestion(first.asText());
                }
            }
            result.setKeywords(stringList(root.path("keywords")));
            if (root.has("matchScore")) {
                result.setMatchScore(BigDecimal.valueOf(root.path("matchScore").asDouble(0)));
            }
            result.setMatchReason(text(root, "matchReason"));
            result.setRiskLevel(text(root, "riskLevel"));
            result.setRiskReason(text(root, "riskReason"));
            result.setMissingFields(stringList(root.path("missingFields")));
            result.setSensitiveWords(stringList(root.path("sensitiveWords")));
            result.setRecommendedItemIds(longList(root.path("recommendations")));
            return result;
        } catch (RuntimeException ex) {
            throw new IllegalArgumentException("AI JSON 解析失败");
        }
    }

    public String extractJson(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("AI 返回为空");
        }
        String value = raw.trim();
        if (value.startsWith("```")) {
            int firstLine = value.indexOf('\n');
            int lastFence = value.lastIndexOf("```");
            if (firstLine >= 0 && lastFence > firstLine) {
                value = value.substring(firstLine + 1, lastFence).trim();
            }
        }
        int start = value.indexOf('{');
        int end = value.lastIndexOf('}');
        if (start < 0 || end <= start) {
            throw new IllegalArgumentException("AI 未返回 JSON 对象");
        }
        return value.substring(start, end + 1);
    }

    private String text(JsonNode root, String field) {
        JsonNode node = root.path(field);
        return node.isMissingNode() || node.isNull() ? null : node.asText();
    }

    private List<String> stringList(JsonNode node) {
        List<String> result = new ArrayList<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                String value = item.isObject() ? item.path("word").asText(item.toString()) : item.asText();
                if (value != null && !value.trim().isEmpty()) {
                    result.add(value.trim());
                }
            }
        }
        return result;
    }

    private List<Long> longList(JsonNode node) {
        List<Long> result = new ArrayList<>();
        if (node != null && node.isArray()) {
            for (JsonNode item : node) {
                if (item.canConvertToLong()) {
                    result.add(item.asLong());
                }
            }
        }
        return result;
    }
}
